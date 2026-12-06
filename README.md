# AgentLab 智能体工程学习社区

基于 Spring Boot 3.4 + Spring AI + SQLite + Thymeleaf 的 **智能体工程学习平台**：系统化课程、Agent 开发路线、讨论论坛、测验、学习进度、流式 AI 助手、Java 代码沙箱与 MCP 在线开发台。

> 这是可本地运行的**学习型 Web 应用**，不是可发布到 Maven Central 的 SDK。

## 功能概览

- 约 107 篇中文课程种子（Prompt、Chain、Agent Loop、RAG、LangGraph、MCP、Harness 等）
- 智能体工程路线：从模型基础、工具调用到知识接入、编排和生产评估
- 开发者论坛：分类发帖、详情阅读与登录用户回复
- 多阶段学习路线与成就展示
- 课程测验、注册登录与进度统计
- OpenAI 兼容流式 AI 助手（SSE，默认可接智谱，可切换供应商）
- 本机 JDK Java 代码沙箱
- MCP 在线开发台（含 `test-mcp/echo_server.py` 示例）

## MySQL 与 Redis（本地开发）

应用使用 MySQL 保存课程、账号、学习进度、测验、聊天与论坛数据，使用 Redis 缓存登录凭据查询（缓存 10 分钟）。复制 `src/main/resources/application-local.yml.example` 为已被 Git 忽略的 `application-local.yml`，设置 MySQL 和 Redis 连接参数。MySQL 数据库 `ai_study_site` 会在首次连接时自动创建。

从旧 SQLite 文件迁移时，先在本地配置好 MySQL/Redis，然后仅在第一次启动时设置 `APP_MIGRATION_SQLITE_TO_MYSQL=true`。应用会导入 `langchain-learning.db` 中的用户、课程、题目、答题、学习进度和聊天记录；成功后取消该环境变量再正常启动。SQLite 文件会保留作备份。

## 安全声明（必读）

Java 沙箱与 MCP 开发台会在**本机**执行编译与外部进程。

- 本项目定位为 **本地 / 受信环境** 下的学习工具
- **不要**在未加固的情况下把服务暴露到公网当作 SaaS 使用
- 请勿在沙箱中运行不可信代码；MCP 配置中的 `command` 具有与本机用户同等权限

## 环境要求

- JDK 17+
- Maven 3.9+（或使用本机已安装的 Maven）
- （可选）任意 OpenAI 兼容供应商的 API Key（默认示例对接智谱：[open.bigmodel.cn](https://open.bigmodel.cn)）
- （可选）Python 3，用于运行 MCP echo 示例



## 快速开始

```bash
# 1. 克隆仓库后进入项目目录

# 2. 配置模型 API Key（二选一）
#    方式 A：环境变量
export AI_API_KEY=你的密钥          # Windows PowerShell: $env:AI_API_KEY="你的密钥"
#    也可使用 OPENAI_API_KEY

#    方式 B：本地配置文件（已被 .gitignore 忽略）
cp src/main/resources/application-local.yml.example src/main/resources/application-local.yml
# 然后编辑 application-local.yml，填入 api-key

# 3. 启动
mvn spring-boot:run

# 4. 浏览器访问
# http://localhost:8080

## win 命令行启动

# 结束占用 8080 的进程（如有）
Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue |
  ForEach-Object { Stop-Process -Id $_.OwningProcess -Force }

# 设置 JDK / Maven 并启动
$env:JAVA_HOME = "D:\Develop\Java\jdk-17"
$env:Path = "D:\Develop\Java\jdk-17\bin;D:\Develop\apache-maven-3.8.1\bin;" + $env:Path
mvn -B spring-boot:run
```

打包运行：

```bash
mvn -B package -DskipTests
java -jar target/langchain-learning-1.0.0.jar
```

## Docker 部署

仓库已包含 `Dockerfile` 与 `docker-compose.yml`。CNB 镜像：

`docker.cnb.cool/gail_hu/hello-cnb/ai-study-site:latest`

```bash
# 1. 配置环境变量
cp .env.example .env
# 编辑 .env，填写 AI_API_KEY 等

# 2a. 拉取 CNB 镜像并启动
docker compose pull
docker compose up -d

# 2b. 或本地构建后启动
docker compose up -d --build

# 3. 访问 http://localhost:8080
# 查看日志：docker compose logs -f
# 停止：docker compose down
```

### 打包并推送镜像到 CNB

根目录提供脚本（默认推送到 `docker.cnb.cool/gail_hu/hello-cnb/ai-study-site`）：

```bash
# Linux / macOS
chmod +x push-image.sh
export CNB_TOKEN=你的访问令牌   # 首次或凭据失效时
./push-image.sh                 # 推送 1.0.0 + latest
./push-image.sh 1.0.1           # 指定版本

# Windows
set CNB_TOKEN=你的访问令牌
push-image.bat
push-image.bat 1.0.1
```



### 可选配置


| 变量 / 配置                                                          | 说明                                                          |
| ---------------------------------------------------------------- | ----------------------------------------------------------- |
| `AI_API_KEY` / `OPENAI_API_KEY` / `spring.ai.openai.api-key`     | 模型 API Key（默认占位 `demo`，聊天不可用）                               |
| `AI_BASE_URL` / `spring.ai.openai.base-url`                      | OpenAI 兼容 API 根地址（默认智谱 `https://open.bigmodel.cn/api/paas`） |
| `AI_COMPLETIONS_PATH` / `spring.ai.openai.chat.completions-path` | Chat Completions 路径（默认 `/v4/chat/completions`）              |
| `AI_MODEL` / `spring.ai.openai.chat.options.model`               | 模型名（默认 `glm-4-flash`）                                       |
| `SPRING_PROFILES_ACTIVE`                                         | 默认 `local`                                                  |
| `SANDBOX_JDK_HOME` / `sandbox.jdk-home`                          | 沙箱使用的 JDK 路径；留空则探测 `JAVA_HOME`                              |




### MCP 示例

1. 确保本机可执行 `python`
2. 参考仓库根目录的 `mc1.example.json` / `mc2.example.json`，或直接使用已提交的相对路径样例 `mc1.json` / `mc2.json`
3. 在页面「MCP 开发台」中加载配置并连接



## 技术栈


| 层   | 技术                                             |
| --- | ---------------------------------------------- |
| 后端  | Spring Boot 3.4.5、Spring Data JPA、WebFlux（SSE） |
| AI  | Spring AI 1.0.0 → OpenAI 兼容 Chat（默认可接智谱 GLM）   |
| 数据  | SQLite                                         |
| 前端  | Thymeleaf + 原生 JS/CSS                          |
| MCP | 官方 Java SDK 0.9.0                              |


Maven 坐标：`top.mengbaihe:langchain-learning:1.0.0`  
Java 包名：`top.mengbaihe.langchainlearning`

## 项目结构（精简）

```
├── pom.xml
├── mc1.json / mc2.json          # MCP 样例（相对路径）
├── mc1.example.json / mc2.example.json
├── test-mcp/echo_server.py
└── src/main/
    ├── java/top/mengbaihe/langchainlearning/
    └── resources/
        ├── application.yml
        ├── application-local.yml.example
        ├── static/
        └── templates/
```

更完整的开源就绪说明见 [OPEN_SOURCE_READY.md](OPEN_SOURCE_READY.md)。

## 贡献

见 [CONTRIBUTING.md](CONTRIBUTING.md)。安全问题请按 [SECURITY.md](SECURITY.md) 私下报告。

## 许可证

[MIT](LICENSE)

## 致谢与商标

- LangChain、LangGraph、LlamaIndex 等为各自权利人的商标或项目名称，本仓库仅用于学习介绍
- 智谱 AI / GLM 为智谱相关产品；使用其 API 需遵守智谱服务条款
- 课程中的代码示例多为教学用途，引用第三方片段时请以各原项目许可证为准

---



## English Summary

**LangChain Learning Center** is a local-first Chinese learning web app (Spring Boot + Spring AI + SQLite) with lessons, quizzes, progress tracking, streaming chat via OpenAI-compatible APIs, a Java code sandbox, and an MCP playground.

**Security:** The sandbox and MCP features execute processes on your machine. Run only in trusted local environments; do not expose this app to the public Internet without hardening.

**Quick start:** JDK 17+, set `AI_API_KEY` (or copy `application-local.yml.example`), then `mvn spring-boot:run` and open `http://localhost:8080`. Licensed under MIT.
