package top.mengbaihe.langchainlearning.service;

import top.mengbaihe.langchainlearning.entity.Lesson;
import top.mengbaihe.langchainlearning.repository.LessonRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class LessonService {

    private final LessonRepository lessonRepository;

    public LessonService(LessonRepository lessonRepository) {
        this.lessonRepository = lessonRepository;
    }

    public List<Lesson> listAll() {
        return lessonRepository.findAllByOrderByCategoryAscOrderIndexAsc();
    }

    public Lesson getById(Long id) {
        return lessonRepository.findById(id).orElse(null);
    }

    public long count() {
        return lessonRepository.count();
    }

    /**
     * 简易关键词检索，用于 AI 助手回答时注入相关教程上下文。
     */
    public List<Lesson> search(String question, int limit) {
        Set<Lesson> result = new LinkedHashSet<>();
        String[] keywords = question.trim().toLowerCase().split("[\\s,，。?？!！]+");
        for (String kw : keywords) {
            if (kw.length() < 2) {
                continue;
            }
            result.addAll(lessonRepository.searchByKeyword(kw, PageRequest.of(0, limit)));
            if (result.size() >= limit) {
                break;
            }
        }
        return result.stream().limit(limit).toList();
    }

    /**
     * 标题/摘要优先检索：用于意图路由，避免正文偶然命中导致误匹配。
     * 会把主题词拆成英文单词与中文词组逐个尝试，任一命中即返回。
     */
    public List<Lesson> searchByTitle(String keyword, int limit) {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }
        String s = keyword.trim().toLowerCase();
        java.util.LinkedHashSet<String> tokens = new java.util.LinkedHashSet<>();
        tokens.add(s);
        // 英文单词（rag / memory / agent 等）
        java.util.regex.Matcher ascii = java.util.regex.Pattern.compile("[a-zA-Z]{3,}").matcher(s);
        while (ascii.find()) {
            tokens.add(ascii.group());
        }
        // 中文词组（连续汉字段）
        java.util.regex.Matcher cjk = java.util.regex.Pattern.compile("[\\u4e00-\\u9fff]{2,}").matcher(s);
        while (cjk.find()) {
            tokens.add(cjk.group());
        }
        Set<Lesson> result = new LinkedHashSet<>();
        for (String t : tokens) {
            result.addAll(lessonRepository.searchInTitleOrSummary(t, PageRequest.of(0, limit)));
            if (result.size() >= limit) {
                break;
            }
        }
        // 标题包含关键词的排前面，摘要命中的排后面
        List<String> tokenList = new java.util.ArrayList<>(tokens);
        return result.stream()
                .sorted(java.util.Comparator.comparingInt(l ->
                        tokenList.stream().mapToInt(t ->
                                l.getTitle().toLowerCase().contains(t) ? 0 : 1).min().orElse(1)))
                .limit(limit)
                .toList();
    }
}
