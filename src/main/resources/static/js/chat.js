// 全局 AI 助手浮窗：可拖动机器人按钮 + 对话面板，POST /api/chat 解析 SSE

const chatBox = document.getElementById('chat-box');
const chatForm = document.getElementById('chat-form');
const chatText = document.getElementById('chat-text');
const chatSend = document.getElementById('chat-send');
const aiRoot = document.getElementById('ai-assistant');
const aiPanel = document.getElementById('ai-panel');
const aiFab = document.getElementById('ai-fab');
const aiClose = document.getElementById('ai-panel-close');
const aiQuick = document.getElementById('ai-quick');

const POSITION_KEY = 'ai-assistant-pos';
const DRAG_THRESHOLD = 6;

let currentMsg = null; // { bubble, trace, answer }
let panelOpen = false;

function renderContent(el, text) {
    el.innerHTML = '';
    const parts = String(text).split(/(\/lesson\/\d+)/g);
    parts.forEach(part => {
        const match = part.match(/^\/lesson\/(\d+)$/);
        if (match) {
            const link = document.createElement('a');
            link.href = '/lesson/' + match[1];
            link.className = 'chat-lesson-link';
            link.textContent = '📄 前往课程';
            el.appendChild(link);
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
    openAssistant();
    chatText.value = text;
    chatForm.dispatchEvent(new Event('submit', { cancelable: true }));
}

function clampPosition(left, top, width, height) {
    const margin = 12;
    const maxLeft = window.innerWidth - width - margin;
    const maxTop = window.innerHeight - height - margin;
    return {
        left: Math.max(margin, Math.min(left, maxLeft)),
        top: Math.max(margin, Math.min(top, maxTop))
    };
}

function applyFabPosition(left, top) {
    const size = aiFab.offsetWidth || 56;
    const pos = clampPosition(left, top, size, size);
    aiRoot.style.left = pos.left + 'px';
    aiRoot.style.top = pos.top + 'px';
    aiRoot.style.right = 'auto';
    aiRoot.style.bottom = 'auto';
    updatePanelAnchor(pos.left, pos.top, size);
    return pos;
}

function updatePanelAnchor(left, top, size) {
    const panelWidth = Math.min(400, window.innerWidth - 32);
    const panelHeight = Math.min(560, window.innerHeight - 120);
    const spaceAbove = top;
    const spaceBelow = window.innerHeight - top - size;
    const spaceRight = window.innerWidth - left - size;

    aiRoot.classList.toggle('panel-below', spaceAbove < panelHeight + 24 && spaceBelow > spaceAbove);
    aiRoot.classList.toggle('panel-left', spaceRight < panelWidth && left > spaceRight);
}

function savePosition(left, top) {
    try {
        localStorage.setItem(POSITION_KEY, JSON.stringify({ left, top }));
    } catch (_) { /* 忽略存储失败 */ }
}

function restorePosition() {
    try {
        const raw = localStorage.getItem(POSITION_KEY);
        if (!raw) return;
        const saved = JSON.parse(raw);
        if (typeof saved.left === 'number' && typeof saved.top === 'number') {
            applyFabPosition(saved.left, saved.top);
        }
    } catch (_) { /* 忽略损坏数据 */ }
}

function openAssistant(presetQuestion) {
    if (!aiPanel || !aiFab) return;
    panelOpen = true;
    aiPanel.hidden = false;
    aiRoot.classList.add('is-open');
    aiFab.setAttribute('aria-label', '关闭 AI 助手');
    const rect = aiRoot.getBoundingClientRect();
    updatePanelAnchor(rect.left, rect.top, rect.width);
    if (presetQuestion) {
        chatText.value = presetQuestion;
    }
    setTimeout(() => chatText.focus(), 50);
}

function closeAssistant() {
    if (!aiPanel || !aiFab) return;
    panelOpen = false;
    aiPanel.hidden = true;
    aiRoot.classList.remove('is-open');
    aiFab.setAttribute('aria-label', '打开 AI 助手');
}

function toggleAssistant() {
    if (panelOpen) closeAssistant();
    else openAssistant();
}

// 对外暴露：页面 CTA 可调用
window.openAiAssistant = openAssistant;
window.ask = ask;

function setupDrag() {
    if (!aiFab || !aiRoot) return;

    let dragging = false;
    let moved = false;
    let startX = 0;
    let startY = 0;
    let originLeft = 0;
    let originTop = 0;
    let pointerId = null;

    function onPointerDown(event) {
        if (event.button != null && event.button !== 0) return;
        dragging = true;
        moved = false;
        pointerId = event.pointerId;
        aiFab.setPointerCapture(pointerId);
        const rect = aiRoot.getBoundingClientRect();
        originLeft = rect.left;
        originTop = rect.top;
        startX = event.clientX;
        startY = event.clientY;
        aiRoot.classList.add('is-dragging');
        event.preventDefault();
    }

    function onPointerMove(event) {
        if (!dragging) return;
        const deltaX = event.clientX - startX;
        const deltaY = event.clientY - startY;
        if (Math.abs(deltaX) > DRAG_THRESHOLD || Math.abs(deltaY) > DRAG_THRESHOLD) {
            moved = true;
        }
        if (moved) {
            applyFabPosition(originLeft + deltaX, originTop + deltaY);
        }
    }

    function onPointerUp(event) {
        if (!dragging) return;
        dragging = false;
        aiRoot.classList.remove('is-dragging');
        try {
            if (pointerId != null) aiFab.releasePointerCapture(pointerId);
        } catch (_) { /* 已释放则忽略 */ }
        pointerId = null;

        if (moved) {
            const rect = aiRoot.getBoundingClientRect();
            const pos = applyFabPosition(rect.left, rect.top);
            savePosition(pos.left, pos.top);
            return;
        }
        toggleAssistant();
    }

    aiFab.addEventListener('pointerdown', onPointerDown);
    aiFab.addEventListener('pointermove', onPointerMove);
    aiFab.addEventListener('pointerup', onPointerUp);
    aiFab.addEventListener('pointercancel', onPointerUp);
}

if (aiClose) {
    aiClose.addEventListener('click', closeAssistant);
}

if (aiQuick) {
    aiQuick.addEventListener('click', (event) => {
        const button = event.target.closest('[data-ask]');
        if (!button) return;
        ask(button.getAttribute('data-ask'));
    });
}

document.addEventListener('keydown', (event) => {
    if (event.key === 'Escape' && panelOpen) closeAssistant();
});

window.addEventListener('resize', () => {
    if (!aiRoot || !aiRoot.style.left) return;
    const rect = aiRoot.getBoundingClientRect();
    applyFabPosition(rect.left, rect.top);
});

if (chatForm) {
    chatForm.addEventListener('submit', async (event) => {
        event.preventDefault();
        const question = chatText.value.trim();
        if (!question) return;

        openAssistant();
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
}

if (chatText) {
    chatText.addEventListener('input', () => {
        chatText.style.height = 'auto';
        chatText.style.height = Math.min(chatText.scrollHeight, 120) + 'px';
    });
    chatText.addEventListener('keydown', (event) => {
        if (event.key === 'Enter' && !event.shiftKey) {
            event.preventDefault();
            chatForm.requestSubmit();
        }
    });
}

restorePosition();
setupDrag();

const lessonAskBtn = document.getElementById('lesson-ask-btn');
if (lessonAskBtn) {
    lessonAskBtn.addEventListener('click', () => {
        const title = lessonAskBtn.getAttribute('data-lesson-title') || '本课';
        openAssistant('我想请教关于《' + title + '》这节课的问题：');
    });
}

// 支持 ?open=assistant / ?ask= 或 hash 打开助手
(function bootFromUrl() {
    const params = new URLSearchParams(location.search);
    const askParam = params.get('ask');
    if (askParam) {
        openAssistant(askParam);
        return;
    }
    if (params.get('open') === 'assistant'
        || location.hash === '#ai-assistant'
        || location.hash === '#ask') {
        openAssistant();
    }
})();
