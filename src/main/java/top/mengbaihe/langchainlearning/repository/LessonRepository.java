package top.mengbaihe.langchainlearning.repository;

import top.mengbaihe.langchainlearning.entity.Lesson;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findAllByOrderByCategoryAscOrderIndexAsc();

    @Query("select l from Lesson l where lower(l.title) like lower(concat('%', :kw, '%')) " +
            "or lower(l.summary) like lower(concat('%', :kw, '%')) " +
            "or lower(l.content) like lower(concat('%', :kw, '%'))")
    List<Lesson> searchByKeyword(@Param("kw") String keyword, Pageable pageable);

    @Query("select l from Lesson l where lower(l.title) like lower(concat('%', :kw, '%')) " +
            "or lower(l.summary) like lower(concat('%', :kw, '%'))")
    List<Lesson> searchInTitleOrSummary(@Param("kw") String keyword, Pageable pageable);
}
