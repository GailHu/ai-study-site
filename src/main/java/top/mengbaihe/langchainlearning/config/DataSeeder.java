package top.mengbaihe.langchainlearning.config;

import top.mengbaihe.langchainlearning.entity.Lesson;
import top.mengbaihe.langchainlearning.entity.QuizQuestion;
import top.mengbaihe.langchainlearning.repository.LessonRepository;
import top.mengbaihe.langchainlearning.repository.QuizQuestionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 启动时增量灌入种子数据：教程课程 + 课后练习题。
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final LessonRepository lessonRepository;
    private final QuizQuestionRepository quizQuestionRepository;

    public DataSeeder(LessonRepository lessonRepository, QuizQuestionRepository quizQuestionRepository) {
        this.lessonRepository = lessonRepository;
        this.quizQuestionRepository = quizQuestionRepository;
    }

    @Override
    public void run(String... args) {
        seedLessons();
        seedQuizzes();
    }

    private void seedLessons() {
        List<Lesson> seeds = SeedLessons.all();
        var existingTitles = new java.util.HashSet<String>();
        lessonRepository.findAll().forEach(l -> existingTitles.add(l.getTitle()));

        List<Lesson> toAdd = seeds.stream()
                .filter(l -> !existingTitles.contains(l.getTitle()))
                .toList();
        if (!toAdd.isEmpty()) {
            lessonRepository.saveAll(toAdd);
            log.info("已补充 {} 篇新教程种子数据", toAdd.size());
        } else {
            log.info("教程数据已是最新，共 {} 篇", existingTitles.size());
        }
    }

    private void seedQuizzes() {
        // orderIndex → lessonId 映射（题库用 orderIndex 作稳定键）
        Map<Integer, Long> lessonIdByOrder = lessonRepository.findAll().stream()
                .collect(Collectors.toMap(Lesson::getOrderIndex, Lesson::getId));

        int added = 0;
        for (SeedQuizzes.QuestionSeed seed : SeedQuizzes.all()) {
            Long lessonId = lessonIdByOrder.get(seed.orderIndex());
            if (lessonId == null) {
                continue;
            }
            if (quizQuestionRepository.existsByLessonIdAndQuestion(lessonId, seed.question())) {
                continue;
            }
            QuizQuestion q = new QuizQuestion();
            q.setLessonId(lessonId);
            q.setQuestion(seed.question());
            q.setOptionA(seed.a());
            q.setOptionB(seed.b());
            q.setOptionC(seed.c());
            q.setOptionD(seed.d());
            q.setAnswer(seed.answer());
            q.setExplanation(seed.explanation());
            quizQuestionRepository.save(q);
            added++;
        }
        if (added > 0) {
            log.info("已补充 {} 道练习题", added);
        } else {
            log.info("练习题已是最新，共 {} 道", quizQuestionRepository.count());
        }
    }
}
