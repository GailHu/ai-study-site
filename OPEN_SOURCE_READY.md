# 项目总结与开源就绪评估

> 文档日期：2026-09-06  
> 最近更新：2026-09-06（已按本文 P0/P1 完成开源基础设施改造）

---

## 1. 一句话定位

**LangChain 学习中心**是一个可本地运行的中文学习型 Web 应用：用 Spring Boot + Spring AI + SQLite 提供系统化课程、测验、进度追踪、流式 AI 助手、Java 代码沙箱与 MCP 在线开发台。

它是**应用/教学站**，不是可发布到 Maven Central 的 SDK/库。

| 项 | 现状 |
|----|------|
| Maven 坐标 | `top.mengbaihe:langchain-learning:1.0.0` |
| 描述 | LangChain 学习网站 - Spring AI + SQLite（见 `pom.xml`） |
| Java 包名 | `top.mengbaihe.langchainlearning` |
| 默认端口 | `8080` |
| 内容语言 | 几乎全中文（UI / 课程 / 代码注释） |
| 许可证 | MIT |

---

## 2. 核心能力

| 能力 | 说明 |
|------|------|
| 课程阅读 | 启动时由 `DataSeeder` + `SeedLessons*.java` 灌入约 **97** 篇中文课程 |
| 学习路线 | 多阶段路径（入门 → Prompt / RAG / LangGraph / MCP / Harness 等）+ 成就展示 |
| 测验 | 课程配套测验与作答记录 |
| 账号与进度 | 注册登录、学习进度统计（密码 BCrypt） |
| AI 助手 | Spring AI → OpenAI 兼容 Chat（默认智谱 `glm-4-flash`），SSE 流式聊天 |
| Java 沙箱 | 本机 JDK 编译运行用户提交的 Java 代码 |
| MCP 开发台 | 连接 MCP 服务、列举/调用工具；附带 `test-mcp/echo_server.py` 示例 |

主要页面路由：`/`、`/lesson/{id}`、`/roadmap`、`/chat`、`/sandbox`、`/mcp`、`/progress`、`/login`、`/register`。

主要 API：`/api/auth/*`、`/api/progress*`、`/api/quiz`、`/api/sandbox/run`、`/api/mcp/*`、`/api/chat`（SSE）、`/api/chat/history`。

---

## 3. 技术栈

| 层 | 技术 |
|----|------|
| 语言 | Java 17（`pom.xml`）；辅助 Python（MCP 示例） |
| 框架 | Spring Boot **3.4.5** |
| Web UI | Spring Web + Thymeleaf + 静态 JS/CSS |
| 数据 | Spring Data JPA + SQLite + Hibernate community dialect |
| AI | Spring AI **1.0.0** → `spring-ai-starter-model-openai`（OpenAI 兼容） |
| 其他 | WebFlux（SSE）、MCP Java SDK `0.9.0`、`spring-security-crypto`（仅 BCrypt） |
| 构建 | Maven |

---

## 4. 架构概览

```mermaid
flowchart LR
  Browser[Browser_Thymeleaf_JS] --> PageCtrl[PageController]
  Browser --> ApiCtrl[ApiController]
  ApiCtrl --> Services[Chat_Quiz_Sandbox_MCP_User]
  Services --> JPA[Spring_Data_JPA]
  JPA --> SQLite[(SQLite_DB)]
  Services --> Zhipu[Spring_AI_ZhipuAI]
  DataSeeder[DataSeeder_SeedLessons] --> SQLite
```

### 关键入口与模块

| 路径 | 职责 |
|------|------|
| `src/main/java/.../LangchainLearningApplication.java` | Spring Boot 启动入口 |
| `controller/PageController.java` | 页面路由与学习路线数据 |
| `controller/ApiController.java` | REST / SSE API |
| `config/DataSeeder.java` + `SeedLessons*.java` / `SeedQuizzes.java` | 课程与题库种子 |
| `service/ChatService.java` / `IntentService.java` / `LessonService.java` | AI 助手、意图、课程检索 |
| `service/SandboxService.java` | 本地 JDK 编译运行沙箱 |
| `service/McpPlaygroundService.java` | MCP 连接与工具调用 |
| `service/UserService.java` / `ProgressService.java` / `QuizService.java` | 账号、进度、测验 |
| `resources/templates/*` + `static/js/*` | 前端页面与交互 |
| `test-mcp/echo_server.py` | MCP echo 示例服务 |

### 目录结构（精简）

```
langchain-learning/
├── LICENSE / README.md / SECURITY.md / CONTRIBUTING.md / CHANGELOG.md
├── OPEN_SOURCE_READY.md
├── .gitignore
├── .github/workflows/ci.yml
├── .github/ISSUE_TEMPLATE/ / PULL_REQUEST_TEMPLATE.md
├── pom.xml
├── mc1.json / mc2.json / *.example.json
├── test-mcp/echo_server.py
└── src/main/
    ├── java/top/mengbaihe/langchainlearning/
    └── resources/
        ├── application.yml
        ├── application-local.yml.example
        ├── static/
        └── templates/
```

本地运行产物（已被 gitignore，勿提交）：`langchain-learning.db`、`app.log`、`application-local.yml`。

---

## 5. 本地运行

详见 [README.md](README.md)。摘要：

1. 安装 **JDK 17+** 与 **Maven**
2. （可选）配置 `ZHIPUAI_API_KEY`，或复制 `application-local.yml.example` → `application-local.yml`
3. `mvn spring-boot:run` → `http://localhost:8080`
4. 沙箱可选：`SANDBOX_JDK_HOME`
5. MCP 示例：`test-mcp/echo_server.py` + `mc1.json` / `mc2.json`

---

## 6. 改造后仓库状态

| 项 | 状态 |
|----|------|
| Git | **已初始化**，本地已有提交 |
| README / LICENSE / CONTRIBUTING / SECURITY / CHANGELOG | **已具备** |
| `.gitignore` | **已具备** |
| CI、Issue/PR 模板 | **已具备** |
| 自动化测试 | `pom` 含 test 依赖；CI 执行 `mvn -B verify`（尚无业务测试类） |
| 密钥 | 占位 `demo` + 环境变量；local 配置不入库 |
| MCP 样例 | 相对路径 + `*.example.json` |
| 语言 | 中文为主；README 含 English Summary |
| 远程推送 | **待你创建 GitHub 远程后执行** |

---

## 7. 已具备（开源友好的基础）

- 可运行的完整学习站与较丰富的中文课程内容（约 97 课 + 多阶段路线）
- 密钥配置已走环境变量占位模式，未见真实 Key
- 用户密码使用 BCrypt（`UserService`）
- MCP 示例脚本可作为教学附属一并开源
- 技术栈版本较新（Spring Boot 3.4 / Spring AI 1.0）
- 开源基础设施（P0 + P1）已落地

---

## 8. 开源项完成情况

### P0 — 开源前必须做

1. ~~Git + `.gitignore`~~ **完成**
2. ~~`README.md`（含安全声明）~~ **完成**
3. ~~`LICENSE`（MIT）~~ **完成**
4. ~~清洗敏感与本地痕迹 / example 配置~~ **完成**
5. ~~修正 Maven `groupId` 与 Java 包名~~ **完成**（`top.mengbaihe` / `top.mengbaihe.langchainlearning`）
6. ~~安全声明写入 README~~ **完成**

### P1 — 强烈建议

- ~~`SECURITY.md`~~ **完成**
- ~~`CONTRIBUTING.md` + Issue/PR 模板~~ **完成**
- ~~GitHub Actions CI~~ **完成**
- ~~`CHANGELOG.md`~~ **完成**
- ~~英文 README 摘要~~ **完成**

### P2 — 仍可选（未做）

- 最小业务冒烟测试
- `CODE_OF_CONDUCT.md`
- Docker / Compose 一键运行
- 更完整的第三方致谢页（README 已有简短致谢）

---

## 9. 后续发布路径

1. ~~清产物 / `.gitignore` / LICENSE + README / example / groupId / git init~~
2. **创建 GitHub 仓库并推送**（将 `groupId` / README 中的组织名按实际账号调整）
3. 开启 GitHub Private vulnerability reporting，并视需要更新 `SECURITY.md` 联系方式
4. （可选）补 P2：Docker、行为准则、冒烟测试

---

## 10. 开源就绪 Checklist

- [x] `.gitignore` 已覆盖 DB / 日志 / local 配置 / IDE / `target`
- [x] 仓库中无真实 API Key、无用户数据库、无本机绝对路径样例
- [x] `LICENSE` 已选定并添加（MIT）
- [x] `README.md` 可独立完成安装与运行
- [x] README 已声明沙箱 / MCP 的安全边界
- [x] `groupId` / 包名已改为 `top.mengbaihe` / `top.mengbaihe.langchainlearning`
- [ ] 已建立 Git 远程并完成首次推送
- [x] （P1）`SECURITY.md` / 贡献指南 / CI
- [ ] （P2）Docker / 行为准则 / 更完整第三方致谢

---

## 11. 结论

P0 与 P1 开源基础设施已就绪，仓库可公开分享；剩余主要是 **创建远程并推送**，以及按需补齐 P2。Maven 坐标与 Java 包名已统一为域名 `mengbaihe.top` 的倒序形式 `top.mengbaihe`。
