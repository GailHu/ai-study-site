// MCP 在线开发台交互

function renderTransport() {
    const t = document.getElementById('mcp-transport').value;
    document.getElementById('mcp-stdio-fields').hidden = t !== 'stdio';
    document.getElementById('mcp-sse-fields').hidden = t === 'stdio';
}

function setStatus(t) {
    document.getElementById('mcp-status').textContent = t;
}

function output(t) {
    document.getElementById('mcp-output').textContent = t;
}

async function connectServer() {
    const name = document.getElementById('mcp-name').value.trim();
    const transport = document.getElementById('mcp-transport').value;
    const body = { name: name, transport: transport, command: null, args: null, url: null };
    if (transport === 'stdio') {
        body.command = document.getElementById('mcp-command').value.trim();
        body.args = document.getElementById('mcp-args').value
            .split('\n').map(s => s.trim()).filter(s => s);
        if (!body.command) { alert('请填写启动命令'); return; }
    } else {
        body.url = document.getElementById('mcp-url').value.trim();
        if (!body.url.startsWith('http')) { alert('请填写合法 URL'); return; }
    }
    setStatus('连接中…');
    try {
        const resp = await fetch('/api/mcp/connect', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        });
        const data = await resp.json();
        if (!resp.ok) {
            setStatus('❌ 连接失败');
            output('❌ ' + (data.message || '连接失败'));
            return;
        }
        setStatus('✅ 已连接');
        output('✅ 已连接 [' + name + ']：Server 名称=' + data.serverName
            + ' v' + data.serverVersion + '，暴露工具 ' + data.tools.length + ' 个。');
        await refreshServers();
    } catch (e) {
        setStatus('❌ 请求失败');
        output('网络错误：' + e.message);
    }
}

async function disconnectServer(name) {
    await fetch('/api/mcp/' + encodeURIComponent(name) + '/disconnect', { method: 'POST' });
    await refreshServers();
}

async function refreshServers() {
    const resp = await fetch('/api/mcp/servers');
    const servers = await resp.json();
    const list = document.getElementById('mcp-server-list');
    if (!servers.length) {
        list.innerHTML = '<p class="mcp-empty">尚未连接任何 Server。连接后这里会列出它暴露的全部工具。</p>';
        return;
    }
    list.innerHTML = '';
    servers.forEach(s => {
        const box = document.createElement('div');
        box.className = 'mcp-server-card';
        const head = document.createElement('div');
        head.className = 'mcp-server-head';
        head.innerHTML = '<b>🔗 ' + escapeHtml(s.name) + '</b>' +
            '<span class="mcp-server-info">' + escapeHtml(s.serverName + ' v' + s.serverVersion) +
            ' · ' + s.tools.length + ' 个工具</span>';
        const disc = document.createElement('button');
        disc.className = 'btn btn-ghost btn-sm';
        disc.textContent = '断开';
        disc.onclick = () => disconnectServer(s.name);
        head.appendChild(disc);
        box.appendChild(head);

        if (!s.tools.length) {
            const p = document.createElement('p');
            p.className = 'mcp-empty';
            p.textContent = '该 Server 未暴露任何工具。';
            box.appendChild(p);
        }
        s.tools.forEach(tool => {
            const row = document.createElement('div');
            row.className = 'mcp-tool';
            const title = document.createElement('div');
            title.className = 'mcp-tool-title';
            title.innerHTML = '<code>' + escapeHtml(tool.name) + '</code>' +
                '<span>' + escapeHtml(tool.description || '') + '</span>';
            row.appendChild(title);

            const argsInput = document.createElement('textarea');
            argsInput.className = 'mcp-args-input';
            argsInput.rows = 2;
            argsInput.spellcheck = false;
            argsInput.value = JSON.stringify(sampleArgs(tool.inputSchema));
            argsInput.title = '按 inputSchema 填写 JSON 参数';
            row.appendChild(argsInput);

            const callBtn = document.createElement('button');
            callBtn.className = 'btn btn-primary btn-sm';
            callBtn.textContent = '▶ 调用';
            callBtn.onclick = () => callTool(s.name, tool.name, argsInput.value);
            row.appendChild(callBtn);

            box.appendChild(row);
        });
        list.appendChild(box);
    });
}

async function callTool(serverName, toolName, argsText) {
    let args;
    try {
        args = argsText.trim() ? JSON.parse(argsText) : {};
    } catch (e) {
        output('❌ 参数不是合法 JSON：' + e.message);
        setStatus('❌ 参数错误');
        return;
    }
    setStatus('调用中…');
    try {
        const resp = await fetch('/api/mcp/' + encodeURIComponent(serverName) + '/call', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ tool: toolName, arguments: args })
        });
        const data = await resp.json();
        if (data.text === undefined) {
            output('❌ ' + (data.message || '调用失败'));
            setStatus('❌ 调用失败');
            return;
        }
        output('▶ ' + toolName + '(' + JSON.stringify(args) + ')\n\n' + (data.text || '（无返回内容）'));
        setStatus(data.ok ? '✅ 调用成功' : '⚠️ 工具返回错误');
    } catch (e) {
        output('网络错误：' + e.message);
        setStatus('❌ 请求失败');
    }
}

// 根据 inputSchema 生成参数样例
function sampleArgs(schema) {
    const obj = {};
    if (schema && schema.properties) {
        Object.keys(schema.properties).forEach(k => {
            const p = schema.properties[k];
            obj[k] = p.default !== undefined ? p.default
                : (p.type === 'number' || p.type === 'integer' ? 0
                    : p.type === 'boolean' ? false
                        : (p.description ? '示例：' + p.description : ''));
        });
    }
    return obj;
}

function escapeHtml(s) {
    const d = document.createElement('div');
    d.textContent = String(s == null ? '' : s);
    return d.innerHTML;
}

renderTransport();
refreshServers();
