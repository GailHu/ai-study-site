package top.mengbaihe.langchainlearning.repository;

import top.mengbaihe.langchainlearning.entity.ForumReply;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ForumReplyRepository extends JpaRepository<ForumReply, Long> {
    List<ForumReply> findByPost_IdOrderByCreatedAtAsc(Long postId);
    long countByPost_Id(Long postId);
}
