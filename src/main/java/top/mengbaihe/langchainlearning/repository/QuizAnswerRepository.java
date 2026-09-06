package top.mengbaihe.langchainlearning.repository;

import top.mengbaihe.langchainlearning.entity.QuizAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuizAnswerRepository extends JpaRepository<QuizAnswer, Long> {

    Optional<QuizAnswer> findByUserIdAndQuestionId(Long userId, Long questionId);

    List<QuizAnswer> findByUserId(Long userId);

    boolean existsByUserIdAndQuestionIdAndCorrectTrue(Long userId, Long questionId);
}
