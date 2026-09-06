package top.mengbaihe.langchainlearning.repository;

import top.mengbaihe.langchainlearning.entity.LearningProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProgressRepository extends JpaRepository<LearningProgress, Long> {

    List<LearningProgress> findByUserId(Long userId);

    Optional<LearningProgress> findByUserIdAndLessonId(Long userId, Long lessonId);

    long countByUserIdAndStatus(Long userId, String status);

    void deleteByUserId(Long userId);
}
