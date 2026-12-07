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
import java.util.concurrent.TimeUnit;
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
            ProcessOutput compilation = exec(sandboxProcess(dir,
                    bin("javac"), "-J-Xmx128m", "-encoding", "UTF-8", src.toString()), COMPILE_TIMEOUT_MS);
            if (compilation.timedOut()) {
                return new RunResult(false, "", "【编译失败】\n（编译超时）",
                        System.currentTimeMillis() - start, "编译超时");
            }
            if (compilation.exitCode() != 0) {
                String diagnostics = (compilation.stderr() + "\n" + compilation.stdout()).strip();
                if (diagnostics.isEmpty()) {
                    diagnostics = "javac 退出码：" + compilation.exitCode();
                }
                return new RunResult(false, "", "【编译失败】\n" + diagnostics,
                        System.currentTimeMillis() - start, "编译失败");
            }

            // ---- 运行（SecurityManager 沙箱策略）----
            Path policy = dir.resolve("sandbox.policy");
            Files.writeString(policy, buildPolicy(dir), StandardCharsets.UTF_8);
            ProcessBuilder rp = sandboxProcess(dir,
                    bin("java"),
                    "-Xmx128m",
                    "-Dfile.encoding=UTF-8",
                    "-Dstdout.encoding=UTF-8",
                    "-Dstderr.encoding=UTF-8",
                    "-Djava.security.manager=default",
                    "-Djava.security.policy==" + policy.toAbsolutePath(),
                    "-cp", dir.toAbsolutePath().toString(),
                    className);
            ProcessOutput out = exec(rp, RUN_TIMEOUT_MS);
            boolean ok = !out.timedOut() && out.exitCode() == 0;
            String stderr = filterJvmWarnings(out.stderr());
            String message;
            if (out.timedOut()) {
                message = "运行超时（超过 " + RUN_TIMEOUT_MS / 1000 + " 秒，已强制终止）";
            } else if (!ok) {
                message = "运行失败（退出码：" + out.exitCode() + "）";
            } else {
                message = stderr.isBlank() ? "运行成功" : "运行结束（有错误输出）";
            }
            return new RunResult(ok, out.stdout(),
                    stderr.isBlank() ? "" : "【标准错误】\n" + stderr,
                    System.currentTimeMillis() - start, message);
        } catch (Exception e) {
            log.error("沙箱执行失败", e);
            return new RunResult(false, "", "沙箱执行异常：" + e.getMessage(),
                    System.currentTimeMillis() - start, "执行异常");
        } finally {
            cleanup(dir);
        }
    }

    private record ProcessOutput(String stdout, String stderr, int exitCode, boolean timedOut) {
    }

    private ProcessBuilder sandboxProcess(Path dir, String... command) {
        ProcessBuilder pb = new ProcessBuilder(command).directory(dir.toFile());
        // 沙箱子进程使用自己的 JVM 配置，避免继承宿主应用的 JVM 启动选项。
        for (String option : List.of("JAVA_TOOL_OPTIONS", "_JAVA_OPTIONS", "JDK_JAVA_OPTIONS", "JDK_JAVAC_OPTIONS")) {
            pb.environment().remove(option);
        }
        return pb;
    }

    private ProcessOutput exec(ProcessBuilder pb, long timeoutMs) throws IOException, InterruptedException {
        Path outFile = Files.createTempFile("jc-out", ".txt");
        Path errFile = null;
        Process process = null;
        try {
            errFile = Files.createTempFile("jc-err", ".txt");
            pb.redirectOutput(outFile.toFile());
            pb.redirectError(errFile.toFile());
            process = pb.start();
            boolean timedOut = !process.waitFor(timeoutMs, TimeUnit.MILLISECONDS);
            if (timedOut) {
                process.destroyForcibly();
                process.waitFor(2, TimeUnit.SECONDS);
            }
            return new ProcessOutput(Files.readString(outFile), Files.readString(errFile),
                    timedOut ? -1 : process.exitValue(), timedOut);
        } finally {
            if (process != null && process.isAlive()) {
                process.destroyForcibly();
            }
            Files.deleteIfExists(outFile);
            if (errFile != null) {
                Files.deleteIfExists(errFile);
            }
        }
    }

    /** 过滤启动时固定的 SecurityManager 提示，保留用户程序写入的告警。 */
    private static String filterJvmWarnings(String stderr) {
        if (stderr == null || stderr.isBlank()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String line : stderr.split("\r?\n")) {
            if (!line.equals("WARNING: A command line option has enabled the Security Manager")
                    && !line.equals("WARNING: The Security Manager is deprecated and will be removed in a future release")) {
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
