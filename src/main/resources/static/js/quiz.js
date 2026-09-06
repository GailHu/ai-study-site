// 课后练习：提交答案 → 判题 → 高亮正确/错误 + 显示解析

async function answerQuiz(btn) {
    const item = btn.closest('.quiz-item');
    if (item.classList.contains('quiz-passed')) return; // 已答对则锁定

    const qid = Number(item.dataset.qid);
    const opt = btn.dataset.opt;

    // 若曾答错过（解锁状态），先清除旧的标记
    item.querySelectorAll('.quiz-opt').forEach(b => b.classList.remove('q-correct', 'q-wrong'));
    btn.classList.add('q-picked');

    let data;
    try {
        const resp = await fetch('/api/quiz', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ questionId: qid, answer: opt })
        });
        data = await resp.json();
    } catch (e) {
        btn.classList.remove('q-picked');
        return;
    }
    if (data.answer === undefined) return;

    item.querySelectorAll('.quiz-opt').forEach(b => {
        b.classList.remove('q-picked');
        if (b.dataset.opt === data.answer) {
            b.classList.add('q-correct');
        } else if (b === btn && !data.correct) {
            b.classList.add('q-wrong');
        }
    });

    if (data.correct) {
        item.classList.add('quiz-passed');
    }

    const ex = item.querySelector('.quiz-explain');
    ex.hidden = false;
    ex.textContent = (data.correct ? '✅ 回答正确！' : '❌ 正确答案是 ' + data.answer + '。')
        + (data.explanation ? ' ' + data.explanation : '');
}
