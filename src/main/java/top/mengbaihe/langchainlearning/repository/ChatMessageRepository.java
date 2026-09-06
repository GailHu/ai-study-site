package top.mengbaihe.langchainlearning.repository;

import top.mengbaihe.langchainlearning.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    List<ChatMessage> findTop20ByUserIdOrderByIdAsc(Long userId);

    List<ChatMessage> findTop50ByUserIdOrderByIdDesc(Long userId);
}
