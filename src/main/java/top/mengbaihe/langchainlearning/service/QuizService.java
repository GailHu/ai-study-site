package top.mengbaihe.langchainlearning.service;

import top.mengbaihe.langchainlearning.entity.QuizAnswer;
import top.mengbaihe.langchainlearning.entity.QuizQuestion;
import top.mengbaihe.langchainlearning.repository.QuizAnswerRepository;
import top.mengbaihe.langchainlearning.repository.QuizQuestionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class QuizService {

    private final QuizQuestionRepository quizQuestionRepository;
    private final QuizAnswerRepository quizAnswerRepository;

    public QuizService(QuizQuestionRepository quizQuestionRepository,
                       QuizAnswerRepository quizAnswerRepository) {
        this.quizQuestionRepository = quizQuestionRepository;
        this.quizAnswerRepository = quizAnswerRepository;
    }

    public List<QuizQuestion> forLesson(Long lessonId) {
        return quizQuestionRepository.findByLessonIdOrderByIdAsc(lessonId);
    }

    /** 用户已答对的题目 id 集合 */
    public Set<Long> passedQuestionIds(Long userId) {
        if (userId == null || userId <= 0) {
            return Set.of();
        }
        return quizAnswerRepository.findByUserId(userId).stream()
                .filter(QuizAnswer::isCorrect)
                .map(QuizAnswer::getQuestionId)
                .collect(Collectors.toSet());
    }

    public record QuizResult(boolean correct, String answer, String explanation) {
    }

    /**
     * 判题并记录（登录用户）。匿名用户也可作答，仅不保存记录。
     */
    public QuizResult check(Long userId, Long questionId, String choice) {
        QuizQuestion q = quizQuestionRepository.findById(questionId).orElse(null);
        if (q == null) {
            return null;
        }
        boolean correct = q.getAnswer().equalsIgnoreCase(choice == null ? "" : choice.trim());
        if (userId != null && userId > 0) {
            QuizAnswer record = quizAnswerRepository
                    .findByUserIdAndQuestionId(userId, questionId)
                    .orElseGet(() -> new QuizAnswer(userId, questionId, correct));
            record.setCorrect(correct);
            record.setUpdatedAt(LocalDateTime.now());
            quizAnswerRepository.save(record);
        }
        return new QuizResult(correct, q.getAnswer(), q.getExplanation());
    }
}
