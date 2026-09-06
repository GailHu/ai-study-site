package top.mengbaihe.langchainlearning.service;

import top.mengbaihe.langchainlearning.entity.ChatMessage;
import top.mengbaihe.langchainlearning.entity.Lesson;
import top.mengbaihe.langchainlearning.repository.ChatMessageRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 编排式 AI 助手：意图识别 → 工具/知识检索 → 生成回答 的多步骤智能体流水线。
 * 每个步骤作为 SSE 事件推送给前端，执行轨迹完全可观察。
 * 模型调用走 OpenAI 兼容接口（ChatModel），供应商由 application 配置切换。
 */
@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    private static final ObjectMapper JSON = new ObjectMapper();

    private static final String SYSTEM_PROMPT = """
            你是一位精通 LangChain（Python 与 JS 版）的中文学习导师"链链"。
            请遵守：
            1. 用简体中文回答，语气耐心友好，面向正在学习 LangChain 的开发者。
            2. 优先依据【参考资料】中的教程内容回答；资料不足时可用你自己的知识补充，并保持准确。
            3. 涉及代码时给出简洁、可运行的示例，默认使用 Python 版 LangChain 语法。
            4. 回答控制在合理篇幅，先给结论再展开，必要时分点说明。
            """;

    private static final String NO_KEY_MESSAGE =
            "抱歉，AI 助手还未配置 API Key。请打开项目中的 src/main/resources/application-local.yml，"
                    + "把 spring.ai.openai.api-key 改为你的密钥（默认对接智谱 OpenAI 兼容接口，也可按 application.yml 注释切换供应商），"
                    + "保存后重启应用即可使用。你仍然可以浏览网站上的全部 LangChain 教程内容。";

    private final ChatModel chatModel;
    private final ChatMessageRepository chatMessageRepository;
    private final LessonService lessonService;
    private final ProgressService progressService;
    private final IntentService intentService;
    private final String apiKey;
    private final String modelName;

    public ChatService(ChatModel chatModel,
                       ChatMessageRepository chatMessageRepository,
                       LessonService lessonService,
                       ProgressService progressService,
                       IntentService intentService,
                       org.springframework.core.env.Environment env) {
        this.chatModel = chatModel;
        this.chatMessageRepository = chatMessageRepository;
        this.lessonService = lessonService;
        this.progressService = progressService;
        this.intentService = intentService;
        this.apiKey = env.getProperty("spring.ai.openai.api-key", "");
        this.modelName = env.getProperty("spring.ai.openai.chat.options.model", "unknown");
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank() && !"demo".equals(apiKey);
    }

    /**
     * 智能体编排入口。返回 SSE 事件流：
     * {"t":"step","name":"...","detail":"..."} —— 编排步骤轨迹
     * {"t":"chunk","text":"..."}               —— 回答文本片段
     */
    public Flux<String> chat(Long userId, String question) {
        if (userId != null && userId > 0) {
            chatMessageRepository.save(new ChatMessage(userId, "user", question));
        }

        List<String> events = new ArrayList<>();
        List<String> matchedLessons = new ArrayList<>();

        // ===== 步骤 1：意图识别 =====
        long t0 = System.currentTimeMillis();
        IntentService.IntentResult detected = intentService.detect(question);
        String subject = detected.keyword() != null ? detected.keyword() : intentService.extractSubject(question);
        String intentDetail = intentName(detected.intent());
        boolean subjectRelevant = detected.intent() == IntentService.Intent.LESSON_RECOMMEND
                || detected.intent() == IntentService.Intent.LESSON_REQUEST;
        if (subjectRelevant && !subject.isBlank()) {
            intentDetail += "（主题槽位：" + subject.trim() + "）";
        }
        events.add(stepEvent("🧠 意图识别", intentDetail + " · " + (System.currentTimeMillis() - t0) + "ms"));

        // ===== 步骤 2：工具调用 / 知识检索 =====
        String answer;
        String genDetail;
        switch (detected.intent()) {
            case PROGRESS_QUERY -> {
                events.add(stepEvent("🛠 工具调用", "progressService.stats() 查询 SQLite 学习进度"));
                answer = handleProgressQuery(userId);
                genDetail = "本地数据直答（未调用大模型）";
            }
            case LESSON_RECOMMEND -> {
                if (isMeaningfulSubject(subject)) {
                    matchedLessons.addAll(lessonService.searchByTitle(subject, 3).stream()
                            .map(Lesson::getTitle).toList());
                }
                events.add(stepEvent("🛠 工具调用", matchedLessons.isEmpty()
                        ? "lessonService.listAll() 按课程顺序取推荐"
                        : "lessonService.searchByTitle() 检索到 " + matchedLessons.size() + " 篇相关教程"));
                answer = handleRecommend(userId, subject);
                genDetail = "本地知识库直答（未调用大模型）";
            }
            case LESSON_REQUEST -> {
                Lesson hit = isMeaningfulSubject(subject)
                        ? lessonService.searchByTitle(subject, 1).stream().findFirst().orElse(null)
                        : null;
                if (hit != null) {
                    matchedLessons.add(hit.getTitle());
                    events.add(stepEvent("🛠 工具调用", "lessonService.searchByTitle() 命中《" + hit.getTitle() + "》"));
                    answer = handleLessonRequest(hit);
                    genDetail = "本地知识库直答（未调用大模型）";
                } else {
                    events.add(stepEvent("🛠 工具调用", "未匹配到具体课程，降级为概念问答链"));
                    return conceptQa(userId, question, events, matchedLessons);
                }
            }
            default -> {
                return conceptQa(userId, question, events, matchedLessons);
            }
        }

        // ===== 步骤 3：生成回答（本地路径） =====
        events.add(stepEvent("✨ 生成回答", genDetail));
        return Flux.concat(Flux.fromIterable(events), textChunk(answer))
                .doOnComplete(() -> saveAssistant(userId, answer));
    }

    /**
     * 概念问答链：知识检索 → LLM 流式生成（或未配置 Key 时的友好提示）。
     */
    private Flux<String> conceptQa(Long userId, String question, List<String> events, List<String> matchedLessons) {
        long t0 = System.currentTimeMillis();
        List<Lesson> related = List.of();
        try {
            related = lessonService.search(question, 3);
        } catch (Exception e) {
            log.warn("检索教程上下文失败: {}", e.getMessage());
        }
        related.forEach(l -> matchedLessons.add(l.getTitle()));
        events.add(stepEvent("🔎 知识检索", related.isEmpty()
                ? "关键词检索未命中教程，使用模型自身知识"
                : "命中 " + related.size() + " 篇教程：" + String.join("、", matchedLessons)
                        + " · " + (System.currentTimeMillis() - t0) + "ms"));

        if (!isConfigured()) {
            events.add(stepEvent("✨ 生成回答", "未配置 API Key，返回引导提示"));
            String answer = NO_KEY_MESSAGE;
            return Flux.concat(Flux.fromIterable(events), textChunk(answer))
                    .doOnComplete(() -> saveAssistant(userId, answer));
        }

        events.add(stepEvent("✨ 生成回答", "OpenAI 兼容接口流式生成中（" + modelName + "）…"));

        List<Message> messages = new ArrayList<>();
        messages.add(new SystemMessage(SYSTEM_PROMPT + buildLessonContext(related)));
        if (userId != null && userId > 0) {
            List<ChatMessage> history = chatMessageRepository.findTop20ByUserIdOrderByIdAsc(userId);
            int from = Math.max(0, history.size() - 10);
            for (ChatMessage m : history.subList(from, history.size())) {
                if ("assistant".equals(m.getRole())) {
                    messages.add(new AssistantMessage(m.getContent()));
                } else {
                    messages.add(new UserMessage(m.getContent()));
                }
            }
        }
        messages.add(new UserMessage(question));

        StringBuilder full = new StringBuilder();
        Flux<String> chunks = chatModel.stream(new Prompt(messages))
                .map(resp -> {
                    if (resp == null || resp.getResult() == null || resp.getResult().getOutput() == null) {
                        return "";
                    }
                    String text = resp.getResult().getOutput().getText();
                    return text == null ? "" : text;
                })
                .filter(s -> !s.isEmpty())
                .doOnNext(full::append)
                .doOnComplete(() -> saveAssistant(userId, full.toString()))
                .onErrorResume(e -> {
                    log.error("AI 调用失败", e);
                    return Flux.just("抱歉，调用 AI 服务时出错了：" + e.getMessage()
                            + "。请检查 spring.ai.openai.api-key / base-url / model 配置是否有效。");
                });
        return Flux.concat(Flux.fromIterable(events), chunks.flatMap(ChatService::textChunk));
    }

    // ---------- 编排事件工具 ----------

    private static String stepEvent(String name, String detail) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("t", "step");
        m.put("name", name);
        m.put("detail", detail);
        return toJson(m);
    }

    private static Flux<String> textChunk(String text) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("t", "chunk");
        m.put("text", text);
        return Flux.just(toJson(m));
    }

    private static String toJson(Object o) {
        try {
            return JSON.writeValueAsString(o);
        } catch (Exception e) {
            return "{\"t\":\"chunk\",\"text\":\"\"}";
        }
    }

    private void saveAssistant(Long userId, String answer) {
        if (userId != null && userId > 0 && answer != null && !answer.isEmpty()) {
            chatMessageRepository.save(new ChatMessage(userId, "assistant", answer));
        }
    }

    private String intentName(IntentService.Intent intent) {
        return switch (intent) {
            case PROGRESS_QUERY -> "查询学习进度";
            case LESSON_RECOMMEND -> "推荐课程";
            case LESSON_REQUEST -> "学习指定课程";
            case CONCEPT_QA -> "概念问答";
        };
    }

    // ---------- 意图处理器 ----------

    /**
     * 查询学习进度：直接读取数据库生成回答，无需 LLM。
     */
    private String handleProgressQuery(Long userId) {
        if (userId == null || userId <= 0) {
            return "登录后我就能帮你记录和查询学习进度啦～点击右上角「注册/登录」即可，全站课程免费学习。";
        }
        var stats = progressService.stats(userId);
        StringBuilder sb = new StringBuilder();
        sb.append("📊 你的学习进度：\n")
                .append("· 已完成 ").append(stats.completed()).append(" / ").append(stats.totalLessons())
                .append(" 篇（完成率 ").append(stats.percent()).append("%）\n")
                .append("· 学习中 ").append(stats.inProgress()).append(" 篇\n");
        var statusMap = progressService.statusMap(userId);
        var next = lessonService.listAll().stream()
                .filter(l -> !"COMPLETED".equals(statusMap.getOrDefault(l.getId(), "")))
                .findFirst();
        if (next.isPresent()) {
            sb.append("\n建议下一课：《").append(next.get().getTitle()).append("》\n")
                    .append("/lesson/").append(next.get().getId());
        } else {
            sb.append("\n全部课程已完成，太棒了！🎉");
        }
        return sb.toString();
    }

    /**
     * 推荐课程：按主题词检索；无主题则推荐下一门未完成课程。
     */
    private String handleRecommend(Long userId, String subject) {
        StringBuilder sb = new StringBuilder();
        if (isMeaningfulSubject(subject)) {
            var hits = lessonService.searchByTitle(subject, 3);
            if (!hits.isEmpty()) {
                sb.append("关于「").append(subject.trim()).append("」，推荐这几篇课程：\n");
                for (var l : hits) {
                    sb.append("· 《").append(l.getTitle()).append("》（").append(l.getDifficulty())
                            .append("）\n  /lesson/").append(l.getId()).append("\n");
                }
                return sb.toString();
            }
        }
        var statusMap = userId != null && userId > 0 ? progressService.statusMap(userId) : java.util.Map.<Long, String>of();
        var lessons = lessonService.listAll().stream()
                .filter(l -> !"COMPLETED".equals(statusMap.getOrDefault(l.getId(), "")))
                .limit(3)
                .toList();
        sb.append("根据课程顺序，建议你接下来学习：\n");
        for (var l : lessons) {
            sb.append("· 《").append(l.getTitle()).append("》（").append(l.getCategory())
                    .append(" / ").append(l.getDifficulty()).append("）\n  /lesson/")
                    .append(l.getId()).append("\n");
        }
        sb.append("\n告诉我你想学的内容，我可以帮你找到对应的课程。");
        return sb.toString();
    }

    /**
     * 学习具体课程：返回课程入口（调用方已保证 lesson 非空）。
     */
    private String handleLessonRequest(Lesson l) {
        return "好的！这就带你进入《" + l.getTitle() + "》：\n/lesson/" + l.getId()
                + "\n\n简介：" + l.getSummary() + "\n学完记得回来告诉我，我帮你推荐下一课 😄";
    }

    /**
     * 主题词是否足够具体：至少 2 个汉字，或至少 3 个连续英文字母（如 rag / agent）。
     */
    private boolean isMeaningfulSubject(String subject) {
        if (subject == null) {
            return false;
        }
        String s = subject.trim();
        if (s.isEmpty()) {
            return false;
        }
        long cjk = s.chars().filter(c -> c >= 0x4E00 && c <= 0x9FFF).count();
        if (cjk >= 2) {
            return true;
        }
        return s.replaceAll("[^a-zA-Z]", "").length() >= 3;
    }

    /**
     * 把检索到的教程拼装成参考资料段落注入 system prompt。
     */
    private String buildLessonContext(List<Lesson> related) {
        if (related.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder("\n\n【参考资料】\n");
        for (Lesson l : related) {
            sb.append("- 《").append(l.getTitle()).append("》(分类: ").append(l.getCategory())
                    .append("): ").append(l.getSummary()).append("\n");
            String content = l.getContent();
            if (content != null && content.length() > 500) {
                content = content.substring(0, 500) + "...";
            }
            sb.append(content == null ? "" : content.replaceAll("<[^>]+>", " ")).append("\n");
        }
        return sb.toString();
    }

    public List<ChatMessage> history(Long userId) {
        List<ChatMessage> recent = chatMessageRepository.findTop50ByUserIdOrderByIdDesc(userId);
        List<ChatMessage> history = new ArrayList<>(recent);
        java.util.Collections.reverse(history);
        return history;
    }
}
