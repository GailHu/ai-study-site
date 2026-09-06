// Java 在线沙箱交互

const EXAMPLES = {
    hello: `public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, LangChain 学习中心！👋");
        System.out.println("这是你的第一段沙箱 Java 代码。");
    }
}`,
    loop: `public class Main {
    public static void main(String[] args) {
        for (int i = 1; i <= 5; i++) {
            String line = "*".repeat(i);
            System.out.printf("%2d: %s%n", i, line);
        }
        int sum = 0;
        for (int i = 1; i <= 100; i++) sum += i;
        System.out.println("1+2+...+100 = " + sum);
    }
}`,
    object: `class Lesson {
    String title;
    String difficulty;

    Lesson(String title, String difficulty) {
        this.title = title;
        this.difficulty = difficulty;
    }

    @Override
    public String toString() {
        return "《" + title + "》[" + difficulty + "]";
    }
}

public class Main {
    public static void main(String[] args) {
        Lesson[] lessons = {
            new Lesson("LangChain 是什么？", "入门"),
            new Lesson("Agents：智能体工作原理", "中级"),
            new Lesson("RAG 检索增强生成：原理", "高级")
        };
        for (Lesson l : lessons) {
            System.out.println("📖 " + l);
        }
    }
}`,
    stream: `import java.util.List;

public class Main {
    record Lesson(String title, int orderIndex) {}

    public static void main(String[] args) {
        List<Lesson> lessons = List.of(
            new Lesson("Prompt Templates", 5),
            new Lesson("Chains 与 LCEL", 8),
            new Lesson("RAG 原理", 13),
            new Lesson("Tokenizer", 46)
        );

        lessons.stream()
               .filter(l -> l.orderIndex() < 20)
               .map(l -> "第" + l.orderIndex() + "课: " + l.title())
               .forEach(System.out::println);

        int total = lessons.stream().mapToInt(Lesson::orderIndex).sum();
        System.out.println("orderIndex 总和 = " + total);
    }
}`,
    string: `public class Main {
    public static void main(String[] args) {
        String s = "LangChain 让 LLM 应用开发更简单";
        System.out.println("长度: " + s.length());
        System.out.println("包含 LLM? " + s.contains("LLM"));

        StringBuilder sb = new StringBuilder();
        for (String w : s.split(" ")) {
            sb.append("[").append(w).append("]");
        }
        System.out.println(sb);

        System.out.println("大写: " + "sandbox".toUpperCase());
    }
}`
};

const codeEl = document.getElementById('sb-code');
const outEl = document.getElementById('sb-output');
const statusEl = document.getElementById('sb-status');
const runBtn = document.getElementById('sb-run');

function loadExample(key) {
    if (EXAMPLES[key]) codeEl.value = EXAMPLES[key];
}

function clearOut() {
    outEl.textContent = '';
    statusEl.textContent = '就绪';
}

function setStatus(t) {
    statusEl.textContent = t;
}

async function runCode() {
    const code = codeEl.value;
    if (!code.trim()) {
        outEl.textContent = '⚠️ 请先输入代码。';
        return;
    }
    runBtn.disabled = true;
    runBtn.textContent = '⏳ 运行中…';
    setStatus('编译运行中…');
    const t0 = Date.now();
    outEl.textContent = '⏳ 正在编译并运行…';

    try {
        const resp = await fetch('/api/sandbox/run', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ code: code })
        });
        const data = await resp.json();
        const secs = ((Date.now() - t0) / 1000).toFixed(2);
        let text = '';
        if (data.output) text += data.output;
        if (data.error) text += (text ? '\n' : '') + data.error;
        if (!text) text = '（无输出）';
        text += '\n\n— ' + (data.message || '') + ' · 耗时 ' + (data.timeMs / 1000).toFixed(2) + 's';
        outEl.textContent = text;
        setStatus(data.ok ? '✅ 完成' : '❌ 未成功');
    } catch (e) {
        outEl.textContent = '网络错误：' + e.message;
        setStatus('❌ 请求失败');
    }

    runBtn.disabled = false;
    runBtn.textContent = '▶ 运行 (Ctrl+Enter)';
}

codeEl.addEventListener('keydown', (e) => {
    if (e.key === 'Enter' && (e.ctrlKey || e.metaKey)) {
        e.preventDefault();
        runCode();
    }
    // Tab 缩进
    if (e.key === 'Tab') {
        e.preventDefault();
        const start = codeEl.selectionStart, end = codeEl.selectionEnd;
        codeEl.value = codeEl.value.slice(0, start) + '    ' + codeEl.value.slice(end);
        codeEl.selectionStart = codeEl.selectionEnd = start + 4;
    }
});

loadExample('hello');
