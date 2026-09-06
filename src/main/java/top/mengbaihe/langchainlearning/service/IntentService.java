package top.mengbaihe.langchainlearning.service;

import org.springframework.stereotype.Service;

/**
 * 规则式意图识别：把用户消息分类为聊天助手要执行的动作。
 * 规则优先于模型 —— 查进度、推课程等结构化意图不依赖 LLM，零成本、低延迟、结果稳定。
 */
@Service
public class IntentService {

    public enum Intent {
        /** 查询学习进度/统计 */
        PROGRESS_QUERY,
        /** 推荐课程 / 不知道学什么 */
        LESSON_RECOMMEND,
        /** 想学习/打开某门具体课程 */
        LESSON_REQUEST,
        /** 概念问答（走 LLM + RAG） */
        CONCEPT_QA
    }

    public record IntentResult(Intent intent, String keyword) {
    }

    public IntentResult detect(String message) {
        String m = message == null ? "" : message.trim().toLowerCase();

        // 1. 查进度
        if (containsAny(m, "进度", "完成率", "学了多少", "学了哪些", "学了什么",
                "完成了几", "学过哪些", "学过什么", "我的学习")) {
            return new IntentResult(Intent.PROGRESS_QUERY, null);
        }

        // 2. 推荐课程
        if (containsAny(m, "推荐", "学什么", "学哪", "从哪开始", "从哪里开始",
                "先学", "入门课", "课程列表", "有哪些课", "路线", "路径")) {
            return new IntentResult(Intent.LESSON_RECOMMEND, extractSubject(m));
        }

        // 3. 学习/打开具体课程
        if (containsAny(m, "怎么学", "打开", "进入", "带我去", "开始学")
                || (m.startsWith("学") && !containsAny(m, "?", "？", "为什么"))) {
            return new IntentResult(Intent.LESSON_REQUEST, extractSubject(m));
        }

        return new IntentResult(Intent.CONCEPT_QA, null);
    }

    /**
     * 从消息里粗略提取主题词：去掉意图关键词与常见虚词后剩下的部分。
     */
    public String extractSubject(String message) {
        String m = message == null ? "" : message;
        String[] stopWords = {"推荐", "我想", "学习", "学一下", "怎么学", "打开", "进入",
                "带我去", "开始学", "一下", "课程", "教我", "讲讲", "介绍", "看看", "学学",
                "帮我", "请问", "什么", "哪门", "哪课", "从哪", "先学", "接下来", "然后",
                "该学", "再学", "点", "？", "?", "。", "，", "！", "！", " ", "该", "要", "想"};
        for (String w : stopWords) {
            m = m.replace(w, " ");
        }
        return m.trim();
    }

    private boolean containsAny(String text, String... keywords) {
        for (String k : keywords) {
            if (text.contains(k)) {
                return true;
            }
        }
        return false;
    }
}
