package top.mengbaihe.langchainlearning.service;

import top.mengbaihe.langchainlearning.entity.ForumPost;
import top.mengbaihe.langchainlearning.entity.ForumReply;
import top.mengbaihe.langchainlearning.repository.ForumPostRepository;
import top.mengbaihe.langchainlearning.repository.ForumReplyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ForumService {
    public static final List<String> CATEGORIES = List.of("Agent 实战", "技术问答", "项目展示", "学习打卡", "工具与资源");
    private final ForumPostRepository postRepository;
    private final ForumReplyRepository replyRepository;

    public ForumService(ForumPostRepository postRepository, ForumReplyRepository replyRepository) {
        this.postRepository = postRepository;
        this.replyRepository = replyRepository;
    }

    public List<ForumPost> list(String category) {
        if (category == null || category.isBlank() || !CATEGORIES.contains(category)) return postRepository.findTop50ByOrderByCreatedAtDesc();
        return postRepository.findTop50ByCategoryOrderByCreatedAtDesc(category);
    }

    public ForumPost findPost(Long id) { return postRepository.findById(id).orElse(null); }

    public List<ForumReply> replies(Long postId) { return replyRepository.findByPost_IdOrderByCreatedAtAsc(postId); }
    public long replyCount(Long postId) { return replyRepository.countByPost_Id(postId); }

    public ForumPost createPost(String title, String category, String content, String authorName) {
        String cleanTitle = title == null ? "" : title.trim();
        String cleanContent = content == null ? "" : content.trim();
        if (cleanTitle.length() < 8 || cleanTitle.length() > 120) throw new IllegalArgumentException("标题请控制在 8 到 120 个字符");
        if (!CATEGORIES.contains(category)) throw new IllegalArgumentException("请选择有效的讨论分类");
        if (cleanContent.length() < 20 || cleanContent.length() > 8000) throw new IllegalArgumentException("正文请控制在 20 到 8000 个字符");
        ForumPost post = new ForumPost();
        post.setTitle(cleanTitle);
        post.setCategory(category);
        post.setContent(cleanContent);
        post.setAuthorName(authorName);
        return postRepository.save(post);
    }

    @Transactional
    public void reply(Long postId, String content, String authorName) {
        ForumPost post = postRepository.findById(postId).orElseThrow(() -> new IllegalArgumentException("帖子不存在"));
        String cleanContent = content == null ? "" : content.trim();
        if (cleanContent.length() < 2 || cleanContent.length() > 3000) throw new IllegalArgumentException("回复请控制在 2 到 3000 个字符");
        ForumReply reply = new ForumReply();
        reply.setPost(post);
        reply.setAuthorName(authorName);
        reply.setContent(cleanContent);
        replyRepository.save(reply);
    }
}
