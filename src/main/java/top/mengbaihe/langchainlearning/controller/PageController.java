package top.mengbaihe.langchainlearning.controller;

import top.mengbaihe.langchainlearning.entity.Lesson;
import top.mengbaihe.langchainlearning.entity.User;
import top.mengbaihe.langchainlearning.service.LessonService;
import top.mengbaihe.langchainlearning.service.ProgressService;
import top.mengbaihe.langchainlearning.service.QuizService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class PageController {

    /** 推荐学习路径的阶段顺序 */
    private static final List<String> LEARNING_PATH = List.of(
            "入门基础", "核心概念", "Prompt Engineering", "AI 工具开发", "机器学习基础",
            "Transformer 架构", "MoE 混合专家", "进阶应用", "Agent Loop", "RAG 进阶", "生态与工具",
            "LlamaIndex", "LangGraph", "MCP 协议", "OpenClaw 实战", "Harness 架构", "实战案例");

    private static final Map<String, String> STAGE_ICONS = Map.ofEntries(
            Map.entry("入门基础", "🐣"), Map.entry("核心概念", "🧩"),
            Map.entry("Prompt Engineering", "✍️"), Map.entry("AI 工具开发", "🔧"),
            Map.entry("机器学习基础", "📐"), Map.entry("Transformer 架构", "🔬"),
            Map.entry("MoE 混合专家", "🧠"), Map.entry("进阶应用", "🚀"),
            Map.entry("Agent Loop", "🔄"), Map.entry("RAG 进阶", "🎯"),
            Map.entry("生态与工具", "🧰"), Map.entry("LlamaIndex", "🦙"),
            Map.entry("LangGraph", "🕸"), Map.entry("MCP 协议", "🔌"),
            Map.entry("OpenClaw 实战", "🦞"), Map.entry("Harness 架构", "🛠"),
            Map.entry("实战案例", "🏆"));

    private static final Map<String, String> STAGE_SUBTITLES = Map.ofEntries(
            Map.entry("入门基础", "认识 LangChain，跑通第一个程序"),
            Map.entry("核心概念", "Prompt、Chain、Memory 三大件"),
            Map.entry("Prompt Engineering", "Few-shot、CoT 与结构化提示"),
            Map.entry("AI 工具开发", "为智能体打造趁手的工具"),
            Map.entry("机器学习基础", "看懂大模型的来路"),
            Map.entry("Transformer 架构", "深入模型的引擎室"),
            Map.entry("MoE 混合专家", "大模型的稀疏化之道"),
            Map.entry("进阶应用", "Agent、RAG 与智能体工程"),
            Map.entry("Agent Loop", "先手写 while，再学框架与生产化"),
            Map.entry("RAG 进阶", "文档切分、多路召回与重排"),
            Map.entry("生态与工具", "LangSmith、LangGraph、LangServe"),
            Map.entry("LlamaIndex", "数据框架：从入门到精通"),
            Map.entry("LangGraph", "有状态智能体编排：从入门到精通"),
            Map.entry("MCP 协议", "AI 应用的 USB-C：从入门到精通"),
            Map.entry("OpenClaw 实战", "开箱即用的个人 AI 助手"),
            Map.entry("Harness 架构", "模型之外的工程脚手架"),
            Map.entry("实战案例", "综合运用，做出真项目"));

    private final LessonService lessonService;
    private final ProgressService progressService;
    private final QuizService quizService;

    public PageController(LessonService lessonService, ProgressService progressService, QuizService quizService) {
        this.lessonService = lessonService;
        this.progressService = progressService;
        this.quizService = quizService;
    }

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        List<Lesson> lessons = lessonService.listAll();
        Map<String, List<Lesson>> byCategory = lessons.stream()
                .collect(Collectors.groupingBy(Lesson::getCategory, Collectors.toList()));

        User user = currentUser(session);
        model.addAttribute("user", user);
        model.addAttribute("byCategory", byCategory);
        model.addAttribute("totalLessons", lessons.size());
        model.addAttribute("categoryCount", byCategory.size());
        if (user != null) {
            model.addAttribute("statusMap", progressService.statusMap(user.getId()));
            model.addAttribute("stats", progressService.stats(user.getId()));
        }
        return "index";
    }

    @GetMapping("/lesson/{id}")
    public String lesson(@PathVariable Long id, Model model, HttpSession session) {
        Lesson lesson = lessonService.getById(id);
        if (lesson == null) {
            return "redirect:/";
        }
        List<Lesson> all = lessonService.listAll();
        Lesson prev = null;
        Lesson next = null;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId().equals(id)) {
                prev = i > 0 ? all.get(i - 1) : null;
                next = i < all.size() - 1 ? all.get(i + 1) : null;
                break;
            }
        }

        User user = currentUser(session);
        model.addAttribute("user", user);
        model.addAttribute("lesson", lesson);
        model.addAttribute("prev", prev);
        model.addAttribute("next", next);
        model.addAttribute("status", user != null
                ? progressService.statusMap(user.getId()).getOrDefault(id, "NOT_STARTED")
                : "NOT_STARTED");
        model.addAttribute("quizzes", quizService.forLesson(id));
        model.addAttribute("passedIds", quizService.passedQuestionIds(user != null ? user.getId() : 0L));
        return "lesson";
    }

    @GetMapping("/progress")
    public String progress(Model model, HttpSession session) {
        User user = currentUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        List<Lesson> lessons = lessonService.listAll();
        model.addAttribute("user", user);
        model.addAttribute("byCategory", lessons.stream()
                .collect(Collectors.groupingBy(Lesson::getCategory, Collectors.toList())));
        model.addAttribute("statusMap", progressService.statusMap(user.getId()));
        model.addAttribute("stats", progressService.stats(user.getId()));
        return "progress";
    }

    @GetMapping("/chat")
    public String chat() {
        return "redirect:/?open=assistant";
    }

    @GetMapping("/sandbox")
    public String sandbox(Model model, HttpSession session) {
        model.addAttribute("user", currentUser(session));
        return "sandbox";
    }

    @GetMapping("/mcp")
    public String mcp(Model model, HttpSession session) {
        model.addAttribute("user", currentUser(session));
        return "mcp";
    }

    /**
     * 学习路线图：按推荐顺序把全部分类串成可视化学习旅程。
     */
    @GetMapping("/roadmap")
    public String roadmap(Model model, HttpSession session) {
        User user = currentUser(session);
        List<Lesson> lessons = lessonService.listAll();
        Map<String, List<Lesson>> byCategory = lessons.stream()
                .collect(Collectors.groupingBy(Lesson::getCategory, Collectors.toList()));
        Map<Long, String> statusMap = user != null
                ? progressService.statusMap(user.getId()) : Map.of();

        List<Map<String, Object>> stages = new java.util.ArrayList<>();
        int no = 1;
        for (String category : LEARNING_PATH) {
            List<Lesson> stageLessons = byCategory.getOrDefault(category, List.of());
            long done = stageLessons.stream()
                    .filter(l -> "COMPLETED".equals(statusMap.getOrDefault(l.getId(), "")))
                    .count();
            Map<String, Object> stage = new java.util.HashMap<>();
            stage.put("no", no++);
            stage.put("category", category);
            stage.put("icon", STAGE_ICONS.getOrDefault(category, "📘"));
            stage.put("subtitle", STAGE_SUBTITLES.getOrDefault(category, ""));
            stage.put("lessons", stageLessons);
            stage.put("done", done);
            stage.put("total", stageLessons.size());
            stage.put("percent", stageLessons.isEmpty() ? 0 : done * 100 / stageLessons.size());
            stage.put("finished", !stageLessons.isEmpty() && done == stageLessons.size());
            stages.add(stage);
        }

        // 成就系统
        var stats = user != null ? progressService.stats(user.getId()) : null;
        long completed = stats != null ? stats.completed() : 0;
        List<Map<String, Object>> achievements = new java.util.ArrayList<>();
        achievements.add(achievement("🌱", "启程", "完成第 1 篇课程", completed >= 1));
        achievements.add(achievement("🔥", "渐入佳境", "完成 5 篇课程", completed >= 5));
        achievements.add(achievement("🧩", "概念筑基", "完成「核心概念」全部课程",
                categoryDone(byCategory, statusMap, "核心概念")));
        achievements.add(achievement("🔧", "工具匠人", "完成「AI 工具开发」全部课程",
                categoryDone(byCategory, statusMap, "AI 工具开发")));
        achievements.add(achievement("✍️", "提示词大师", "完成「Prompt Engineering」全部课程",
                categoryDone(byCategory, statusMap, "Prompt Engineering")));
        achievements.add(achievement("📐", "理论筑底", "完成「机器学习基础」全部课程",
                categoryDone(byCategory, statusMap, "机器学习基础")));
        achievements.add(achievement("🔬", "架构透视", "完成「Transformer 架构」全部课程",
                categoryDone(byCategory, statusMap, "Transformer 架构")));
        achievements.add(achievement("🧠", "MoE 架构师", "完成「MoE 混合专家」全部课程",
                categoryDone(byCategory, statusMap, "MoE 混合专家")));
        achievements.add(achievement("🚀", "Agent 探索者", "完成「进阶应用」全部课程",
                categoryDone(byCategory, statusMap, "进阶应用")));
        achievements.add(achievement("🔄", "循环建造者", "完成「Agent Loop」全部课程",
                categoryDone(byCategory, statusMap, "Agent Loop")));
        achievements.add(achievement("🎯", "检索优化师", "完成「RAG 进阶」全部课程",
                categoryDone(byCategory, statusMap, "RAG 进阶")));
        achievements.add(achievement("🦙", "数据框架达人", "完成「LlamaIndex」全部课程",
                categoryDone(byCategory, statusMap, "LlamaIndex")));
        achievements.add(achievement("🕸", "编排大师", "完成「LangGraph」全部课程",
                categoryDone(byCategory, statusMap, "LangGraph")));
        achievements.add(achievement("🔌", "接入专家", "完成「MCP 协议」全部课程",
                categoryDone(byCategory, statusMap, "MCP 协议")));
        achievements.add(achievement("🧠", "学识渊博", "完成 25 篇课程", completed >= 25));
        achievements.add(achievement("🏆", "全站毕业", "完成全部课程",
                stats != null && stats.totalLessons() > 0 && completed == stats.totalLessons()));

        // 下一课：按推荐学习路径顺序找第一篇未完成的
        Lesson nextLesson = LEARNING_PATH.stream()
                .flatMap(cat -> byCategory.getOrDefault(cat, List.of()).stream())
                .filter(l -> !"COMPLETED".equals(statusMap.getOrDefault(l.getId(), "")))
                .findFirst().orElse(null);

        model.addAttribute("user", user);
        model.addAttribute("stages", stages);
        model.addAttribute("statusMap", statusMap);
        model.addAttribute("stats", stats);
        model.addAttribute("achievements", achievements);
        model.addAttribute("nextLesson", nextLesson);
        model.addAttribute("totalLessons", lessons.size());
        return "roadmap";
    }

    private boolean categoryDone(Map<String, List<Lesson>> byCategory,
                                 Map<Long, String> statusMap, String category) {
        List<Lesson> ls = byCategory.getOrDefault(category, List.of());
        if (ls.isEmpty()) {
            return false;
        }
        return ls.stream().allMatch(l -> "COMPLETED".equals(statusMap.getOrDefault(l.getId(), "")));
    }

    private Map<String, Object> achievement(String icon, String name, String desc, boolean unlocked) {
        Map<String, Object> a = new java.util.HashMap<>();
        a.put("icon", icon);
        a.put("name", name);
        a.put("desc", desc);
        a.put("unlocked", unlocked);
        return a;
    }

    @GetMapping("/login")
    public String login(Model model, HttpSession session) {
        if (currentUser(session) != null) {
            return "redirect:/";
        }
        model.addAttribute("user", null);
        return "login";
    }

    @GetMapping("/register")
    public String register(Model model, HttpSession session) {
        if (currentUser(session) != null) {
            return "redirect:/";
        }
        model.addAttribute("user", null);
        return "register";
    }

    private User currentUser(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return null;
        }
        User user = new User();
        user.setId(userId);
        user.setUsername((String) session.getAttribute("username"));
        return user;
    }
}
