// AI 聊天页脚本：POST /api/chat，解析智能体编排 SSE 事件流
// 事件协议：{"t":"step","name":"...","detail":"..."} 步骤轨迹
//           {"t":"chunk","text":"..."} 回答文本片段

const chatBox = document.getElementById('chat-box');
const chatForm = document.getElementById('chat-form');
const chatText = document.getElementById('chat-text');
const chatSend = document.getElementById('chat-send');

let currentMsg = null; // { bubble, trace, answer }

function renderContent(el, text) {
    el.innerHTML = '';
    const parts = String(text).split(/(\/lesson\/\d+)/g);
    parts.forEach(part => {
        const match = part.match(/^\/lesson\/(\d+)$/);
        if (match) {
            const a = document.createElement('a');
            a.href = '/lesson/' + match[1];
            a.className = 'chat-lesson-link';
            a.textContent = '📄 前往课程';
            el.appendChild(a);
        } else if (part) {
            el.appendChild(document.createTextNode(part));
        }
    });
}

function newMessage() {
    const div = document.createElement('div');
    div.className = 'msg assistant';
    const wrap = document.createElement('div');
    wrap.className = 'assistant-wrap';
    const trace = document.createElement('div');
    trace.className = 'chat-trace';
    const bubble = document.createElement('div');
    bubble.className = 'bubble typing';
    wrap.appendChild(trace);
    wrap.appendChild(bubble);
    div.appendChild(wrap);
    chatBox.appendChild(div);
    chatBox.scrollTop = chatBox.scrollHeight;
    return { bubble, trace, answer: '' };
}

function addPlainMessage(role, text) {
    const div = document.createElement('div');
    div.className = 'msg ' + role;
    const bubble = document.createElement('div');
    bubble.className = 'bubble';
    renderContent(bubble, text);
    div.appendChild(bubble);
    chatBox.appendChild(div);
    chatBox.scrollTop = chatBox.scrollHeight;
}

function addStep(name, detail) {
    if (!currentMsg) return;
    const line = document.createElement('div');
    line.className = 'trace-step';
    const nameEl = document.createElement('span');
    nameEl.className = 'trace-name';
    nameEl.textContent = name;
    line.appendChild(nameEl);
    const detailEl = document.createElement('span');
    detailEl.className = 'trace-detail';
    detailEl.textContent = detail;
    line.appendChild(detailEl);
    currentMsg.trace.appendChild(line);
    chatBox.scrollTop = chatBox.scrollHeight;
}

function appendChunk(text) {
    if (!currentMsg) return;
    currentMsg.answer += text;
    renderContent(currentMsg.bubble, currentMsg.answer);
    chatBox.scrollTop = chatBox.scrollHeight;
}

function ask(text) {
    chatText.value = text;
    chatForm.dispatchEvent(new Event('submit', { cancelable: true }));
}

chatForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const question = chatText.value.trim();
    if (!question) return;

    addPlainMessage('user', question);
    chatText.value = '';
    chatText.style.height = 'auto';
    chatSend.disabled = true;
    currentMsg = newMessage();

    try {
        const resp = await fetch('/api/chat', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ message: question })
        });
        if (!resp.ok || !resp.body) {
            throw new Error('HTTP ' + resp.status);
        }
        const reader = resp.body.getReader();
        const decoder = new TextDecoder('utf-8');
        let buffer = '';

        while (true) {
            const { done, value } = await reader.read();
            if (done) break;
            buffer += decoder.decode(value, { stream: true });
            const events = buffer.split('\n\n');
            buffer = events.pop();
            for (const evt of events) {
                for (const line of evt.split('\n')) {
                    if (!line.startsWith('data:')) continue;
                    const payload = line.slice(5).replace(/^ /, '');
                    if (!payload || payload === '[DONE]') continue;
                    try {
                        const ev = JSON.parse(payload);
                        if (ev.t === 'step') {
                            addStep(ev.name, ev.detail || '');
                        } else if (ev.t === 'chunk') {
                            appendChunk(ev.text || '');
                        }
                    } catch (_) { /* 忽略不完整事件 */ }
                }
            }
        }
    } catch (err) {
        if (!currentMsg.answer) {
            appendChunk('网络错误：' + err.message + '，请稍后重试。');
        }
    }

    currentMsg.bubble.classList.remove('typing');
    if (!currentMsg.answer) {
        renderContent(currentMsg.bubble, '（模型没有返回内容，请重试）');
    }
    chatBox.scrollTop = chatBox.scrollHeight;
    chatSend.disabled = false;
    chatText.focus();
    currentMsg = null;
});

// 输入框自动增高
chatText.addEventListener('input', () => {
    chatText.style.height = 'auto';
    chatText.style.height = Math.min(chatText.scrollHeight, 120) + 'px';
});
