package top.mengbaihe.langchainlearning.controller;

import top.mengbaihe.langchainlearning.dto.ApiResult;
import top.mengbaihe.langchainlearning.dto.AuthRequest;
import top.mengbaihe.langchainlearning.dto.ChatRequest;
import top.mengbaihe.langchainlearning.dto.MarkRequest;
import top.mengbaihe.langchainlearning.entity.ChatMessage;
import top.mengbaihe.langchainlearning.entity.User;
import top.mengbaihe.langchainlearning.service.ChatService;
import top.mengbaihe.langchainlearning.service.McpPlaygroundService;
import top.mengbaihe.langchainlearning.service.ProgressService;
import top.mengbaihe.langchainlearning.service.QuizService;
import top.mengbaihe.langchainlearning.service.SandboxService;
import top.mengbaihe.langchainlearning.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    private final UserService userService;
    private final ProgressService progressService;
    private final ChatService chatService;
    private final QuizService quizService;
    private final SandboxService sandboxService;
    private final McpPlaygroundService mcpPlaygroundService;

    public ApiController(UserService userService, ProgressService progressService,
                         ChatService chatService, QuizService quizService, SandboxService sandboxService,
                         McpPlaygroundService mcpPlaygroundService) {
        this.userService = userService;
        this.progressService = progressService;
        this.chatService = chatService;
        this.quizService = quizService;
        this.sandboxService = sandboxService;
        this.mcpPlaygroundService = mcpPlaygroundService;
    }

    // ---------- 认证 ----------

    @PostMapping("/auth/register")
    public ApiResult register(@RequestBody AuthRequest req, HttpSession session) {
        try {
            User user = userService.register(req.username(), req.password());
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            return ApiResult.success();
        } catch (IllegalArgumentException e) {
            return ApiResult.failure(e.getMessage());
        }
    }

    @PostMapping("/auth/login")
    public ApiResult login(@RequestBody AuthRequest req, HttpSession session) {
        try {
            User user = userService.login(req.username(), req.password());
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            return ApiResult.success();
        } catch (IllegalArgumentException e) {
            return ApiResult.failure(e.getMessage());
        }
    }

    @PostMapping("/auth/logout")
    public ApiResult logout(HttpSession session) {
        session.invalidate();
        return ApiResult.success();
    }

    // ---------- 学习进度 ----------

    @PostMapping("/progress")
    public ResponseEntity<ApiResult> markProgress(@RequestBody MarkRequest req, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(ApiResult.failure("请先登录"));
        }
        try {
            progressService.mark(userId, req.lessonId(), req.status());
            return ResponseEntity.ok(ApiResult.success());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResult.failure(e.getMessage()));
        }
    }

    @GetMapping("/progress/stats")
    public Object stats(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return ResponseEntity.status(401).body(ApiResult.failure("请先登录"));
        }
        return progressService.stats(userId);
    }

    // ---------- 练习题 ----------

    public record QuizSubmit(Long questionId, String answer) {
    }

    @PostMapping("/quiz")
    public ResponseEntity<Object> quiz(@RequestBody QuizSubmit req, HttpSession session) {
        if (req.questionId() == null) {
            return ResponseEntity.badRequest().body(ApiResult.failure("缺少题目 ID"));
        }
        Long userId = (Long) session.getAttribute("userId");
        QuizService.QuizResult result = quizService.check(
                userId == null ? 0L : userId, req.questionId(), req.answer());
        if (result == null) {
            return ResponseEntity.badRequest().body(ApiResult.failure("题目不存在"));
        }
        return ResponseEntity.ok(result);
    }

    // ---------- 在线代码沙箱 ----------

    public record SandboxRun(String code) {
    }

    @PostMapping("/sandbox/run")
    public Object runCode(@RequestBody SandboxRun req) {
        return sandboxService.run(req.code());
    }

    // ---------- MCP 在线开发台 ----------

    public record McpConnectRequest(String name, String transport, String command,
                                    List<String> args, String url) {
    }

    @PostMapping("/mcp/connect")
    public Object mcpConnect(@RequestBody McpConnectRequest req) {
        try {
            return mcpPlaygroundService.connect(req.name(), req.transport(),
                    req.command(), req.args(), req.url());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResult.failure(e.getMessage()));
        }
    }

    @PostMapping("/mcp/{name}/disconnect")
    public ApiResult mcpDisconnect(@PathVariable String name) {
        mcpPlaygroundService.disconnect(name);
        return ApiResult.success();
    }

    @GetMapping("/mcp/servers")
    public List<McpPlaygroundService.ServerInfo> mcpServers() {
        return mcpPlaygroundService.listServers();
    }

    public record McpCallRequest(String tool, Map<String, Object> arguments) {
    }

    @PostMapping("/mcp/{name}/call")
    public Object mcpCall(@PathVariable String name, @RequestBody McpCallRequest req) {
        try {
            return mcpPlaygroundService.callTool(name, req.tool(), req.arguments());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(ApiResult.failure(e.getMessage()));
        }
    }

    // ---------- AI 助手 ----------

    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chat(@RequestBody ChatRequest req, HttpSession session) {
        String message = req.message() == null ? "" : req.message().trim();
        if (message.isEmpty()) {
            return Flux.just("请输入你的问题。");
        }
        if (message.length() > 2000) {
            return Flux.just("问题太长了，请精简后重试。");
        }
        Long userId = (Long) session.getAttribute("userId");
        return chatService.chat(userId == null ? 0L : userId, message);
    }

    @GetMapping("/chat/history")
    public List<Map<String, String>> history(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return List.of();
        }
        return chatService.history(userId).stream()
                .map(m -> Map.of("role", m.getRole(), "content", m.getContent()))
                .toList();
    }
}
