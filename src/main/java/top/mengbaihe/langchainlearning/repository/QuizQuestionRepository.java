package top.mengbaihe.langchainlearning.repository;

import top.mengbaihe.langchainlearning.entity.QuizQuestion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {

    List<QuizQuestion> findByLessonIdOrderByIdAsc(Long lessonId);

    boolean existsByLessonIdAndQuestion(Long lessonId, String question);

    long countByLessonIdIn(List<Long> lessonIds);
}
