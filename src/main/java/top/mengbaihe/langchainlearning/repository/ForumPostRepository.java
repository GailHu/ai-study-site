package top.mengbaihe.langchainlearning.repository;

import top.mengbaihe.langchainlearning.entity.ForumPost;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ForumPostRepository extends JpaRepository<ForumPost, Long> {
    List<ForumPost> findTop50ByOrderByCreatedAtDesc();
    List<ForumPost> findTop50ByCategoryOrderByCreatedAtDesc(String category);
}
