package top.mengbaihe.langchainlearning.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * 在线 Java 代码沙箱：编译并运行用户提交的代码。
 *
 * 隔离措施（全部基于本机 JDK，零外置组件）：
 * 1. 每次运行使用独立临时目录，结束后整目录删除；
 * 2. 运行期启用 JVM SecurityManager + 策略文件：仅允许读写本目录，禁网络、禁执行外部程序；
 * 3. 编译 20s / 运行 10s 超时熔断，堆内存限制 128m；
 * 4. 代码体积与黑名单静态校验。
 */
@Service
public class SandboxService {

    private static final Logger log = LoggerFactory.getLogger(SandboxService.class);

    private static final int MAX_CODE_LENGTH = 10_000;
    private static final long COMPILE_TIMEOUT_MS = 20_000;
    private static final long RUN_TIMEOUT_MS = 10_000;

    /** 静态黑名单：直接起进程 / 访问网络等越权尝试 */
    private static final List<Pattern> BLOCKED = List.of(
            Pattern.compile("Runtime\\s*\\.\\s*getRuntime", Pattern.CASE_INSENSITIVE),
            Pattern.compile("new\\s+ProcessBuilder", Pattern.CASE_INSENSITIVE),
            Pattern.compile("java\\.net\\s*\\.", Pattern.CASE_INSENSITIVE),
            Pattern.compile("javax\\.net\\s*\\.", Pattern.CASE_INSENSITIVE),
            Pattern.compile("System\\s*\\.\\s*setSecurityManager", Pattern.CASE_INSENSITIVE),
            Pattern.compile("setSecurityManager\\s*\\(", Pattern.CASE_INSENSITIVE));

    private static final Pattern PUBLIC_CLASS =
            Pattern.compile("public\\s+(?:final\\s+|abstract\\s+)*class\\s+([A-Za-z_]\\w*)");

    private final String jdkHome;

    public SandboxService(Environment env) {
        this.jdkHome = resolveJdkHome(env.getProperty("sandbox.jdk-home", ""));
        log.info("沙箱使用 JDK: {}", jdkHome);
    }

    private String resolveJdkHome(String configured) {
        List<String> candidates = Stream.of(configured,
                System.getenv("SANDBOX_JDK_HOME"),
                System.getenv("JAVA_HOME"),
                "D:/program/JetBrains/IntelliJ IDEA 2025.2.6.1/jbr")
                .filter(c -> c != null && !c.isBlank())
                .toList();
        for (String c : candidates) {
            if (new File(c, "bin" + File.separator + exe("javac")).exists()) {
                return c;
            }
        }
        return ""; // 兜底：依赖 PATH 中的 javac/java
    }

    private static String exe(String name) {
        String os = System.getProperty("os.name", "").toLowerCase();
        return os.contains("win") ? name + ".exe" : name;
    }

    private String bin(String tool) {
        String p = jdkHome.isEmpty() ? tool : jdkHome + File.separator + "bin" + File.separator + exe(tool);
        return new File(p).exists() ? p : tool;
    }

    public record RunResult(boolean ok, String output, String error, long timeMs, String message) {
    }

    public RunResult run(String code) {
        long start = System.currentTimeMillis();
        if (code == null || code.isBlank()) {
            return new RunResult(false, "", "代码不能为空", 0, "请输入代码");
        }
        if (code.length() > MAX_CODE_LENGTH) {
            return new RunResult(false, "", "代码过长（上限 " + MAX_CODE_LENGTH + " 字符）", 0, "代码过长");
        }
        for (Pattern p : BLOCKED) {
            if (p.matcher(code).find()) {
                return new RunResult(false, "", "🚫 沙箱安全策略：代码包含被禁止的越权操作（进程执行/网络访问/修改安全管理器）", 0, "包含被禁止的操作");
            }
        }
        String className = extractClassName(code);

        Path dir = null;
        try {
            dir = Files.createTempDirectory("jc-sandbox-");
            Path src = dir.resolve(className + ".java");
            Files.writeString(src, code, StandardCharsets.UTF_8);

            // ---- 编译 ----
            ProcessBuilder pb = new ProcessBuilder(List.of(bin("javac"), "-encoding", "UTF-8", src.toString()))
                    .directory(dir.toFile())
                    .redirectErrorStream(true);
            String compileOut = exec(pb, COMPILE_TIMEOUT_MS);
            if (!compileOut.isBlank()) {
                return new RunResult(false, "", "【编译失败】\n" + compileOut,
                        System.currentTimeMillis() - start, "编译失败");
            }

            // ---- 运行（SecurityManager 沙箱策略）----
            Path policy = dir.resolve("sandbox.policy");
            Files.writeString(policy, buildPolicy(dir), StandardCharsets.UTF_8);
            ProcessBuilder rp = new ProcessBuilder(List.of(
                    bin("java"),
                    "-Xmx128m",
                    "-Dfile.encoding=UTF-8",
                    "-Dstdout.encoding=UTF-8",
                    "-Dstderr.encoding=UTF-8",
                    "-Djava.security.manager=default",
                    "-Djava.security.policy==" + policy.toAbsolutePath(),
                    "-cp", dir.toAbsolutePath().toString(),
                    className))
                    .directory(dir.toFile())
                    .redirectErrorStream(false);
            RunOutput out = execSplit(rp, RUN_TIMEOUT_MS);
            boolean timedOut = out.timedOut();
            String message = timedOut
                    ? "运行超时（超过 " + RUN_TIMEOUT_MS / 1000 + " 秒，已强制终止）"
                    : (out.stderr().isBlank() ? "运行成功" : "运行结束（有错误输出）");
            return new RunResult(!timedOut, out.stdout(),
                    out.stderr().isBlank() ? "" : "【标准错误】\n" + out.stderr(),
                    System.currentTimeMillis() - start, message);
        } catch (Exception e) {
            log.error("沙箱执行失败", e);
            return new RunResult(false, "", "沙箱执行异常：" + e.getMessage(),
                    System.currentTimeMillis() - start, "执行异常");
        } finally {
            cleanup(dir);
        }
    }

    private record RunOutput(String stdout, String stderr, boolean timedOut) {
    }

    private String exec(ProcessBuilder pb, long timeoutMs) throws IOException, InterruptedException {
        Process p = pb.start();
        if (!p.waitFor(timeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS)) {
            p.destroyForcibly();
            return "（编译超时）";
        }
        return new String(p.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
    }

    private RunOutput execSplit(ProcessBuilder pb, long timeoutMs) throws IOException, InterruptedException {
        File outFile = File.createTempFile("jc-out", ".txt");
        File errFile = File.createTempFile("jc-err", ".txt");
        boolean timedOut = false;
        try {
            pb.redirectOutput(outFile);
            pb.redirectError(errFile);
            Process p = pb.start();
            if (!p.waitFor(timeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                p.destroyForcibly();
                p.waitFor(2, java.util.concurrent.TimeUnit.SECONDS);
                timedOut = true;
            }
            String stdout = new String(Files.readAllBytes(outFile.toPath()), StandardCharsets.UTF_8);
            String stderr = filterJvmWarnings(
                    new String(Files.readAllBytes(errFile.toPath()), StandardCharsets.UTF_8));
            if (timedOut) {
                stdout += "\n（进程已超时终止）";
            }
            return new RunOutput(stdout, stderr, timedOut);
        } finally {
            Files.deleteIfExists(outFile.toPath());
            Files.deleteIfExists(errFile.toPath());
        }
    }

    /** 过滤 SecurityManager 弃用等 JVM 启动告警，避免干扰用户输出 */
    private static String filterJvmWarnings(String stderr) {
        if (stderr == null || stderr.isBlank()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String line : stderr.split("\r?\n")) {
            if (!line.startsWith("WARNING:")) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString().trim();
    }

    /**
     * 策略：以单 = 追加到 JVM 默认策略（保留 JDK 自身授权），额外允许读写本沙箱目录。
     * 不授予网络（SocketPermission）与执行外部程序（可执行文件的 FilePermission）权限。
     */
    private String buildPolicy(Path dir) {
        String path = dir.toAbsolutePath().toString().replace('\\', '/');
        return "grant {\n"
                + "  permission java.io.FilePermission \"" + path + "\", \"read,write,delete\";\n"
                + "  permission java.io.FilePermission \"" + path + "/-\", \"read,write,delete\";\n"
                + "  permission java.util.PropertyPermission \"*\", \"read\";\n"
                + "  permission java.lang.RuntimePermission \"getClassLoader\";\n"
                + "  permission java.lang.RuntimePermission \"setContextClassLoader\";\n"
                + "  permission java.lang.RuntimePermission \"accessDeclaredMembers\";\n"
                + "};\n";
    }

    static String extractClassName(String code) {
        Matcher m = PUBLIC_CLASS.matcher(code);
        if (m.find()) {
            return m.group(1);
        }
        return "Main";
    }

    private void cleanup(Path dir) {
        if (dir == null) {
            return;
        }
        try (Stream<Path> walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (IOException ignored) {
                }
            });
        } catch (IOException ignored) {
        }
    }
}
