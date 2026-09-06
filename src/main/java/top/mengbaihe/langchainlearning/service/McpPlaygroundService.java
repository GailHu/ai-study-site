package top.mengbaihe.langchainlearning.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import io.modelcontextprotocol.client.transport.ServerParameters;
import io.modelcontextprotocol.client.transport.StdioClientTransport;
import io.modelcontextprotocol.spec.McpSchema;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MCP 在线开发台：作为 MCP Client 桥接浏览器与 MCP Server。
 * 支持 stdio（本地子进程）与 SSE/HTTP（远程）两种连接方式。
 * 安全提示：连接的 Server 可在本机执行命令，仅用于本地学习环境，务必只连接可信来源。
 */
@Service
public class McpPlaygroundService {

    private static final Logger log = LoggerFactory.getLogger(McpPlaygroundService.class);
    private static final ObjectMapper JSON = new ObjectMapper();

    private final Map<String, McpSyncClient> clients = new ConcurrentHashMap<>();
    private final Map<String, McpSchema.InitializeResult> initResults = new ConcurrentHashMap<>();
    private final Map<String, String> transports = new ConcurrentHashMap<>();

    public record ToolInfo(String name, String description, Object inputSchema) {
    }

    public record ServerInfo(String name, String transport, List<ToolInfo> tools,
                             String serverName, String serverVersion) {
    }

    public synchronized ServerInfo connect(String name, String transport,
                                           String command, List<String> args, String url) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Server 名称不能为空");
        }
        if (clients.containsKey(name)) {
            throw new IllegalArgumentException("名称已存在，请先断开或换一个名称");
        }
        McpSyncClient client = buildClient(transport, command, args, url);
        McpSchema.InitializeResult init;
        try {
            init = client.initialize();
        } catch (Exception e) {
            try {
                client.close();
            } catch (Exception ignored) {
            }
            throw new IllegalArgumentException("连接/初始化失败：" + rootMessage(e));
        }
        clients.put(name, client);
        initResults.put(name, init);
        transports.put(name, transport.toLowerCase());
        log.info("MCP 开发台已连接 Server [{}] via {}", name, transport);
        return snapshot(name);
    }

    private McpSyncClient buildClient(String transport, String command, List<String> args, String url) {
        if ("stdio".equalsIgnoreCase(transport)) {
            if (command == null || command.isBlank()) {
                throw new IllegalArgumentException("stdio 模式必须提供启动命令");
            }
            ServerParameters params = ServerParameters.builder(command)
                    .args(args == null ? List.of() : args)
                    .build();
            return McpClient.sync(new StdioClientTransport(params))
                    .requestTimeout(Duration.ofSeconds(60))
                    .build();
        }
        if ("sse".equalsIgnoreCase(transport) || "http".equalsIgnoreCase(transport)) {
            if (url == null || !url.startsWith("http")) {
                throw new IllegalArgumentException("HTTP 模式必须提供合法的 URL");
            }
            return McpClient.sync(HttpClientSseClientTransport.builder(url).build())
                    .requestTimeout(Duration.ofSeconds(60))
                    .build();
        }
        throw new IllegalArgumentException("不支持的传输方式：" + transport);
    }

    public synchronized void disconnect(String name) {
        McpSyncClient client = clients.remove(name);
        initResults.remove(name);
        transports.remove(name);
        if (client != null) {
            try {
                client.close();
            } catch (Exception e) {
                log.warn("关闭 MCP Server [{}] 异常: {}", name, e.getMessage());
            }
        }
    }

    public synchronized List<ServerInfo> listServers() {
        List<ServerInfo> result = new ArrayList<>();
        for (String name : clients.keySet()) {
            try {
                result.add(snapshot(name));
            } catch (Exception e) {
                result.add(new ServerInfo(name, "?", List.of(), "（连接异常）", rootMessage(e)));
            }
        }
        return result;
    }

    public synchronized ServerInfo snapshot(String name) {
        McpSyncClient client = require(name);
        List<ToolInfo> tools = new ArrayList<>();
        for (McpSchema.Tool t : client.listTools().tools()) {
            tools.add(new ToolInfo(t.name(), t.description() == null ? "" : t.description(),
                    renderSchema(t.inputSchema())));
        }
        var init = initResults.get(name);
        return new ServerInfo(name, transports.getOrDefault(name, "stdio"), tools,
                init == null || init.serverInfo() == null ? "" : init.serverInfo().name(),
                init == null || init.serverInfo() == null ? "" : init.serverInfo().version());
    }

    public record CallOutput(boolean ok, String text) {
    }

    public synchronized CallOutput callTool(String name, String toolName, Map<String, Object> arguments) {
        McpSyncClient client = require(name);
        McpSchema.CallToolResult result =
                client.callTool(new McpSchema.CallToolRequest(toolName, arguments == null ? Map.of() : arguments));
        StringBuilder sb = new StringBuilder();
        if (result.content() != null) {
            for (Object c : result.content()) {
                if (c instanceof McpSchema.TextContent tc) {
                    sb.append(tc.text()).append("\n");
                } else {
                    sb.append(String.valueOf(c)).append("\n");
                }
            }
        }
        boolean error = Boolean.TRUE.equals(result.isError());
        return new CallOutput(!error && !sb.isEmpty(), sb.toString().trim());
    }

    private McpSyncClient require(String name) {
        McpSyncClient client = clients.get(name);
        if (client == null) {
            throw new IllegalArgumentException("Server [" + name + "] 未连接");
        }
        return client;
    }

    private Object renderSchema(Object schema) {
        try {
            JsonNode node = JSON.valueToTree(schema);
            return JSON.convertValue(node, Object.class);
        } catch (Exception e) {
            return Map.of();
        }
    }

    private String rootMessage(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null) {
            t = t.getCause();
        }
        return t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
    }
}
