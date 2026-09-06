package top.mengbaihe.langchainlearning.service;

import top.mengbaihe.langchainlearning.dto.ProgressStats;
import top.mengbaihe.langchainlearning.entity.LearningProgress;
import top.mengbaihe.langchainlearning.repository.LessonRepository;
import top.mengbaihe.langchainlearning.repository.ProgressRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ProgressService {

    private final ProgressRepository progressRepository;
    private final LessonRepository lessonRepository;

    public ProgressService(ProgressRepository progressRepository, LessonRepository lessonRepository) {
        this.progressRepository = progressRepository;
        this.lessonRepository = lessonRepository;
    }

    @Transactional
    public LearningProgress mark(Long userId, Long lessonId, String status) {
        if (!List.of(LearningProgress.NOT_STARTED, LearningProgress.IN_PROGRESS, LearningProgress.COMPLETED)
                .contains(status)) {
            throw new IllegalArgumentException("无效的学习状态");
        }
        LearningProgress progress = progressRepository.findByUserIdAndLessonId(userId, lessonId)
                .orElseGet(() -> new LearningProgress(userId, lessonId, status));
        progress.setStatus(status);
        progress.setUpdatedAt(LocalDateTime.now());
        return progressRepository.save(progress);
    }

    public Map<Long, String> statusMap(Long userId) {
        return progressRepository.findByUserId(userId).stream()
                .collect(Collectors.toMap(LearningProgress::getLessonId, LearningProgress::getStatus));
    }

    public ProgressStats stats(Long userId) {
        long total = lessonRepository.count();
        long completed = progressRepository.countByUserIdAndStatus(userId, LearningProgress.COMPLETED);
        long inProgress = progressRepository.countByUserIdAndStatus(userId, LearningProgress.IN_PROGRESS);
        double percent = total == 0 ? 0 : Math.round(completed * 1000.0 / total) / 10.0;
        return new ProgressStats(total, completed, inProgress, percent);
    }
}
