// 通用交互脚本

async function logout() {
    await fetch('/api/auth/logout', { method: 'POST' });
    location.href = '/';
}

// 课程详情页：标记学习状态
async function markProgress(status) {
    const lessonId = document.getElementById('lesson-id').value;
    const tip = document.getElementById('mark-tip');
    const resp = await fetch('/api/progress', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ lessonId: Number(lessonId), status: status })
    });
    if (resp.status === 401) {
        location.href = '/login';
        return;
    }
    const data = await resp.json();
    tip.textContent = data.ok ? '已保存 ✓' : (data.message || '保存失败');
    if (data.ok) setTimeout(() => location.reload(), 500);
}

// 进度页表格里的快捷标记
async function markFromRow(btn, status) {
    const lessonId = btn.dataset.lessonId;
    const resp = await fetch('/api/progress', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ lessonId: Number(lessonId), status: status })
    });
    if (resp.ok) location.reload();
}

// 登录 / 注册表单（必须同步返回 false 阻止表单原生提交）
function doAuth(url) {
    const username = document.getElementById('username').value.trim();
    const password = document.getElementById('password').value;
    const errEl = document.getElementById('auth-error');
    errEl.textContent = '';
    fetch(url, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username: username, password: password })
    }).then(resp => resp.json()).then(data => {
        if (data.ok) {
            location.href = '/';
        } else {
            errEl.textContent = data.message || '操作失败，请重试';
        }
    }).catch(() => {
        errEl.textContent = '网络错误，请重试';
    });
    return false;
}
