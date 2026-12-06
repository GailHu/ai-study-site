package top.mengbaihe.langchainlearning.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import top.mengbaihe.langchainlearning.entity.ForumPost;
import top.mengbaihe.langchainlearning.entity.User;
import top.mengbaihe.langchainlearning.service.ForumService;

import java.util.HashMap;
import java.util.Map;

@Controller
public class ForumController {
    private final ForumService forumService;

    public ForumController(ForumService forumService) { this.forumService = forumService; }

    @GetMapping("/forum")
    public String forum(@RequestParam(required = false) String category, Model model, HttpSession session) {
        model.addAttribute("user", currentUser(session));
        model.addAttribute("categories", ForumService.CATEGORIES);
        model.addAttribute("selectedCategory", category == null ? "" : category);
        var posts = forumService.list(category);
        model.addAttribute("posts", posts);
        Map<Long, Long> counts = new HashMap<>();
        posts.forEach(post -> counts.put(post.getId(), forumService.replyCount(post.getId())));
        model.addAttribute("replyCounts", counts);
        return "forum";
    }

    @GetMapping("/forum/new")
    public String newPost(Model model, HttpSession session) {
        User user = currentUser(session);
        if (user == null) return "redirect:/login";
        model.addAttribute("user", user);
        model.addAttribute("categories", ForumService.CATEGORIES);
        return "forum-new";
    }

    @PostMapping("/forum/posts")
    public String createPost(@RequestParam String title, @RequestParam String category,
                             @RequestParam String content, HttpSession session, RedirectAttributes redirect) {
        User user = currentUser(session);
        if (user == null) return "redirect:/login";
        try {
            ForumPost post = forumService.createPost(title, category, content, user.getUsername());
            return "redirect:/forum/posts/" + post.getId();
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/forum/new";
        }
    }

    @GetMapping("/forum/posts/{id}")
    public String post(@PathVariable Long id, Model model, HttpSession session) {
        ForumPost post = forumService.findPost(id);
        if (post == null) return "redirect:/forum";
        model.addAttribute("user", currentUser(session));
        model.addAttribute("post", post);
        model.addAttribute("replies", forumService.replies(id));
        return "forum-post";
    }

    @PostMapping("/forum/posts/{id}/replies")
    public String reply(@PathVariable Long id, @RequestParam String content,
                        HttpSession session, RedirectAttributes redirect) {
        User user = currentUser(session);
        if (user == null) return "redirect:/login";
        try {
            forumService.reply(id, content, user.getUsername());
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/forum/posts/" + id + "#replies";
    }

    private User currentUser(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) return null;
        User user = new User();
        user.setId(userId);
        user.setUsername((String) session.getAttribute("username"));
        return user;
    }
}
