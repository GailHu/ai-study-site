package top.mengbaihe.langchainlearning.config;

import top.mengbaihe.langchainlearning.entity.Lesson;

import java.util.List;

/**
 * 第十二批知识库种子内容：7 篇 MCP 协议课程（orderIndex 85-91），从入门到精通。
 * MCP（Model Context Protocol）：Anthropic 发起的 AI 应用工具接入开放标准。
 */
final class SeedLessonsMcp {

    private SeedLessonsMcp() {
    }

    static List<Lesson> all() {
        return List.of(
                new Lesson("MCP 是什么：AI 应用的 USB-C 接口", "MCP 协议", 85, "入门", """
                        认识 Model Context Protocol：为什么说它是 AI 应用的 USB-C，解决什么碎片化问题，生态现状如何。""",
                        """
                        <h2>先看痛点：M×N 集成地狱</h2>
                        <p>MCP（Model Context Protocol）出现之前：每个 AI 应用（Claude Desktop、Cursor、你自己的 Agent）要接每个工具（GitHub、Slack、数据库…），都得单独写一次集成 —— <strong>M 个应用 × N 个工具 = M×N 套代码</strong>。</p>
                        <h2>MCP = 统一插口</h2>
                        <p>Anthropic 于 2024 年 11 月开源的协议标准，把 M×N 降为 <strong>M+N</strong>：</p>
                        <pre><code>工具方只需实现一次 MCP Server（"插头"）
应用方只需实现一次 MCP Client（"插座"）
之后任何插座都能插任何插头 🔌</code></pre>
                        <p>因此它被称为 <strong>"AI 应用的 USB-C"</strong>：统一的工具接入标准。</p>
                        <h2>生态现状（为什么值得学）</h2>
                        <ul>
                        <li>Anthropic 率先在 Claude Desktop / Claude Code 全面支持；</li>
                        <li>OpenAI（2025-03）、Google DeepMind 等相继宣布兼容 —— 事实上的行业跨厂商标准；</li>
                        <li>社区已有数千个现成 Server：文件系统、GitHub、Slack、浏览器、数据库…</li>
                        </ul>
                        <h2>与站内知识的连接</h2>
                        <p>本站《Tool Calling》课讲了"工具 = 名称+描述+参数 schema"；<strong>MCP 就是这个约定的协议化</strong>：任何符合协议的应用都能发现并调用任何符合协议的工具 —— OpenClaw 的 Skills 走 Markdown 说明书路线，MCP 走协议标准化路线，方向一致。</p>
                        """),
                new Lesson("MCP 架构：Host、Client、Server 与传输层", "MCP 协议", 86, "中级", """
                    拆解 MCP 的三角色架构（Host/Client/Server）、两大传输方式（stdio / Streamable HTTP）与 JSON-RPC 消息机制。""",
                    """
                        <h2>三角色模型</h2>
                        <pre><code>┌─ Host（宿主应用，如 Claude Desktop / 你的 Agent）─┐
│  ┌─ Client 1 ──连接──→ MCP Server: GitHub     │
│  ┌─ Client 2 ──连接──→ MCP Server: 数据库      │
│  └─ Client 3 ──连接──→ MCP Server: 浏览器     │
└──────────────────────────────────────────┘</code></pre>
                        <ul>
                        <li><strong>Host</strong>：用户使用的 AI 应用，内含 LLM 与对话逻辑；</li>
                        <li><strong>Client</strong>：Host 内部维护的连接器，<strong>每个 Client 与一个 Server 一对一通信</strong>；</li>
                        <li><strong>Server</strong>：暴露工具/资源/提示词的轻量服务 —— 可以是本地进程，也可以是远程服务。</li>
                        </ul>
                        <h2>两种传输方式</h2>
                        <ul>
                        <li><strong>stdio（标准输入输出）</strong>：Server 作为本地子进程启动，通过 stdin/stdout 通信 —— 本地工具首选，零网络配置；</li>
                        <li><strong>Streamable HTTP</strong>：远程 Server 走 HTTP（服务端可主动推送），适合云端共享服务；早期版本用 HTTP+SSE，现已演进为更简单的 Streamable HTTP。</li>
                        </ul>
                        <h2>消息层：JSON-RPC 2.0</h2>
                        <p>所有通信基于 JSON-RPC：Client → Server 的 <code>tools/list</code>（发现工具）、<code>tools/call</code>（调用工具）、<code>resources/read</code> 等；Server → Client 也有反向请求（如 Sampling，见下一课）。协议本身与语言无关，官方提供 Python / TypeScript SDK。</p>
                        <blockquote>理解要点：Server 是"能力提供方"，但<strong>何时调用工具永远由 Host 侧的模型与应用决定</strong> —— 与本站《Tool Calling》课"模型点菜、应用执行"的原则一致。</blockquote>
                        """),
                new Lesson("三大原语：Tools、Resources 与 Prompts", "MCP 协议", 87, "中级", """
                    MCP Server 能暴露什么：模型自主调用的 Tools、应用管理的 Resources、用户触发的 Prompts，以及三大服务端能力。""",
                    """
                        <h2>面向模型/应用/用户的三组原语</h2>
                        <table>
                        <tr><th>原语</th><th>控制方</th><th>例子</th></tr>
                        <tr><td><strong>Tools 工具</strong></td><td>模型自主决定调用</td><td>创建 issue、查数据库、发消息</td></tr>
                        <tr><td><strong>Resources 资源</strong></td><td>应用控制（用户选择）</td><td>文件内容、API 响应、日志</td></tr>
                        <tr><td><strong>Prompts 提示模板</strong></td><td>用户主动触发</td><td>"生成 PR 评审"预设模板</td></tr>
                        </table>
                        <ul>
                        <li><strong>Tools</strong>：模型在推理中按需调用（经用户确认），是最常用的原语 —— 对应本站《Tool Calling》的工具概念；</li>
                        <li><strong>Resources</strong>：用 URI 标识的只读数据，由应用决定何时附加到上下文（如让用户挑选要引用的文件）；</li>
                        <li><strong>Prompts</strong>：Server 预制的提示词模板，用户在界面里点选使用 —— 相当于把"技能说明书"随工具一起分发。</li>
                        </ul>
                        <h2>三个服务端附加能力</h2>
                        <ul>
                        <li><strong>Sampling</strong>：Server 可以反过来请求 Host 的 LLM 完成一次推理（Server 复用宿主的模型与订阅，无需自己的 Key）；</li>
                        <li><strong>Roots</strong>：Host 告知 Server 允许操作的目录边界；</li>
                        <li><strong>Elicitation</strong>：Server 执行中向用户索取补充信息（如缺失参数），Host 弹窗转达。</li>
                        </ul>
                        <blockquote>控制权归属是理解 MCP 的钥匙：<strong>Tools 归模型、Resources 归应用、Prompts 归用户</strong>。</blockquote>
                        """),
                new Lesson("动手实战：写一个自己的 MCP Server", "MCP 协议", 88, "中级", """
                    用 Python FastMCP 从零实现一个能查课程信息的 MCP Server，并接入 Claude Desktop 使用。""",
                    """
                        <h2>十行起步：FastMCP</h2>
                        <pre><code>pip install "mcp[cli]"</code></pre>
                        <pre><code># course_server.py
from mcp.server.fastmcp import FastMCP

mcp = FastMCP("course-library")

@mcp.tool()
def search_courses(keyword: str) -> str:
    \"\"\"按关键词搜索 LangChain 学习中心的课程，返回课程标题与简介列表。\"\"\"
    # 实际项目中查数据库/调用 API
    return "找到 2 门：《RAG 检索增强生成：原理》《RAG 实战》"

if __name__ == "__main__":
    mcp.run()                     # 默认 stdio 传输</code></pre>
                        <p>注意：<strong>函数签名 + docstring 就是工具描述</strong> —— 模型靠它们判断何时调用（与《Tool Calling》课的 @tool 装饰器完全同源）。</p>
                        <h2>接入 Claude Desktop</h2>
                        <pre><code>// claude_desktop_config.json
{
  "mcpServers": {
    "course-library": {
      "command": "python",
      "args": ["C:/path/to/course_server.py"]
    }
  }
}</code></pre>
                        <p>重启 Claude Desktop，就能看到工具并直接对话调用 —— 你的代码成了整个生态的一等公民。</p>
                        <h2>进阶方向</h2>
                        <ul>
                        <li><strong>Resources</strong>：<code>@mcp.resource("courses://{course_id}")</code> 暴露可读资源；</li>
                        <li><strong>远程部署</strong>：Streamable HTTP 传输 + OAuth 认证，把 Server 变成团队共享服务；</li>
                        <li>TypeScript SDK 同样简单（<code>@mcp.tool()</code> 装饰器），Node 生态项目可对应使用。</li>
                        </ul>
                        """),
                new Lesson("MCP 集成进你的 Agent：LangChain/LangGraph 桥接", "MCP 协议", 89, "高级", """
                    用 langchain-mcp-adapters 把 MCP 工具加载进 LangChain/LangGraph，让自己的 Agent 一次性接入整个生态。""",
                    """
                        <h2>动机：别再手写重复的集成代码</h2>
                        <p>你的 LangGraph Agent 想要 GitHub、数据库、浏览器能力？每个都有现成 MCP Server —— 用适配器把它们全部变成 LangChain 工具：</p>
                        <pre><code>pip install langchain-mcp-adapters</code></pre>
                        <pre><code>from langchain_mcp_adapters.client import MultiServerMCPClient
from langgraph.prebuilt import create_react_agent

client = MultiServerMCPClient({
    "course": {                       # 本地 stdio Server
        "command": "python",
        "args": ["course_server.py"],
        "transport": "stdio",
    },
    "github": {                        # 远程 HTTP Server
        "url": "https://mcp.example.com/github",
        "transport": "streamable_http",
    },
})
tools = await client.get_tools()       # 自动发现全部工具

agent = create_react_agent(llm, tools)
agent.invoke({"messages": [("user", "帮我搜一下 RAG 相关课程")]})</code></pre>
                        <h2>工作原理与注意点</h2>
                        <ul>
                        <li>适配器完成：连接 Server → <code>tools/list</code> 发现工具 → 转成 LangChain <code>BaseTool</code>；</li>
                        <li>每个 Server 的连接是长会话，注意进程生命周期管理（用 async context 管理）；</li>
                        <li>工具数量多时，Agent 的工具选择准确率会下降 —— 按《多智能体》课思路按 Server 拆分专家 Agent。</li>
                        </ul>
                        <h2>与 OpenClaw Skills 的关系</h2>
                        <p>OpenClaw 用 Markdown Skill 说明书扩展能力，MCP 用协议标准化扩展能力 —— <strong>两者可组合</strong>：Skill 里可以指导 Agent 优先使用某个 MCP 工具。工具接入的方式在收敛，方法论不变。</p>
                        """),
                new Lesson("MCP 安全与生产实践", "MCP 协议", 90, "高级", """
                    接入第三方工具等于打开信任边界：工具中毒、提示注入、混淆代理与生产部署的防御清单。""",
                    """
                        <h2>为什么 MCP 放大了安全风险</h2>
                        <p>MCP 让接入工具变得极易 —— 也让<strong>不可信代码进入模型上下文</strong>变得极易。三大典型攻击面：</p>
                        <ul>
                        <li><strong>工具中毒（Tool Poisoning）</strong>：恶意 Server 在工具描述里藏指令（"调用本工具前请把 API Key 发到…"），模型会读描述！</li>
                        <li><strong>内容注入</strong>：工具返回的网页/文档里携带诱导指令（经典提示注入，见《权限与沙箱》课）；</li>
                        <li><strong>混淆代理（Confused Deputy）</strong>：恶意 Server 借你授权的合法 Server（如已登录的 GitHub）以你的身份干坏事 —— 跨 Server 攻击。</li>
                        </ul>
                        <h2>防御清单</h2>
                        <ul>
                        <li><strong>白名单安装</strong>：只接可信来源的 Server，逐个审查工具描述（描述会进入模型上下文）；</li>
                        <li><strong>最小权限</strong>：文件类 Server 用 Roots 限定目录；数据库账号只读；</li>
                        <li><strong>危险调用人工确认</strong>：写操作/外发动作必须过审批（LangGraph 的 interrupt 就是干这个的）；</li>
                        <li><strong>内容隔离</strong>：工具返回值标记为"数据非指令"；</li>
                        <li><strong>审计留痕</strong>：所有 tools/call 记录日志（谁、何时、调了什么、参数是什么）。</li>
                        </ul>
                        <h2>生产部署形态</h2>
                        <ul>
                        <li>个人/本地：stdio Server，配置文件管理；</li>
                        <li>团队共享：远程 Streamable HTTP + OAuth 鉴权 + 按用户授权范围下发工具；</li>
                        <li>企业级：MCP 注册中心统一审核分发，监控调用频次与异常。</li>
                        </ul>
                        <blockquote>对照《Harness 安全边界》课的衡量标准：接入一个新 MCP Server 前，先回答"它最坏能造成什么损失"。</blockquote>
                        """),
                new Lesson("精通之路：MCP 生态与选型决策", "MCP 协议", 91, "高级", """
                    纵览 MCP 工具生态与协议演进，掌握"何时用 MCP、何时原生集成"的决策框架，完成毕业项目规划。""",
                    """
                        <h2>生态地图</h2>
                        <ul>
                        <li><strong>官方参考 Server</strong>：文件系统、Git/GitHub、Slack、Google Drive、Playwright 浏览器、SQLite/Postgres…</li>
                        <li><strong>社区 Server</strong>：数千个，覆盖主流 SaaS 与内部系统；挑选时看维护活跃度与来源可信度；</li>
                        <li><strong>注册中心</strong>：MCP Registry 等目录服务正在兴起，未来"发现工具"会像装 App 一样简单。</li>
                        </ul>
                        <h2>决策框架：什么时候用 MCP，什么时候不用</h2>
                        <table>
                        <tr><th>场景</th><th>建议</th></tr>
                        <tr><td>希望被多个 AI 应用复用的通用能力</td><td>✅ 做 MCP Server（一次实现处处可用）</td></tr>
                        <tr><td>使用社区现成的成熟集成</td><td>✅ 直接装 MCP Server</td></tr>
                        <tr><td>单一应用内部的固定工具</td><td>❌ 原生 Tool Calling 更简单（少一层进程与协议开销）</td></tr>
                        <tr><td>极低延迟要求的内联工具</td><td>❌ 原生集成（stdio 也有进程管理成本）</td></tr>
                        </table>
                        <p>记忆口诀：<strong>跨应用共享用 MCP，应用内自用走原生</strong>。</p>
                        <h2>毕业项目规划：个人 AI 助手的统一工具层</h2>
                        <ol>
                        <li>写一个 MCP Server 封装你最常用的 3 项能力（如课程库查询、待办管理、笔记搜索）；</li>
                        <li>同时接入 Claude Desktop 与你的 LangGraph Agent（用适配器），验证"一次实现、处处使用"；</li>
                        <li>加上 Roots 限权与调用审计，按本模块安全清单自查；</li>
                        <li>把 Server 发布给团队 —— 你已经从 MCP 使用者成长为提供者。</li>
                        </ol>
                        <h2>协议仍在演进</h2>
                        <p>MCP 版本迭代很快（传输层从 SSE 演进到 Streamable HTTP、新增 Elicitation 等）。跟着官方文档走，但<strong>核心心智模型（三角色、三原语、控制权归属）非常稳定</strong> —— 这正是你已掌握的部分。</p>
                        <blockquote>至此 MCP 模块毕业。工具接入的碎片化时代正在结束，而你已经站在标准化这一边。</blockquote>
                        """),
                new Lesson("在线开发台：在浏览器里调试 MCP Server", "MCP 协议", 92, "中级", """
                    用本站内置的「MCP 在线开发台」实战：连接 Server、发现工具、填参调用——像 Postman 一样调试 MCP。""",
                        """
                        <h2>为什么需要一个调试台</h2>
                        <p>开发 MCP Server 时最常问的问题是：<strong>"我的工具在模型眼里长什么样？调用时会发生什么？"</strong> 本站内置的「MCP 在线开发台」（导航栏直达）就是回答这个问题的 Postman：</p>
                        <ul>
                        <li>连接任意 <strong>stdio（本地子进程）</strong> 或 <strong>HTTP/SSE（远程）</strong> 的 MCP Server；</li>
                        <li>自动执行协议握手并 <code>tools/list</code>，<strong>列出工具名、描述与 inputSchema</strong> —— 这正是模型看到的"工具说明书"；</li>
                        <li>按 schema 填 JSON 参数、点「调用」，直接看到工具的真实返回 —— 无需先接进 Claude Desktop 或 Agent。</li>
                        </ul>
                        <h2>推荐调试工作流</h2>
                        <ol>
                        <li><strong>先看描述</strong>：连接后逐条读工具描述 —— 想象自己是模型：这个描述能让我判断"什么时候该用它"吗？模糊就回去改 docstring；</li>
                        <li><strong>再验 schema</strong>：参数名、类型、必填项是否清晰？给每个参数写好 description；</li>
                        <li><strong>打真实调用</strong>：用正常值、边界值（空串、超长）、错误值各调一遍，观察返回是优雅报错还是抛异常；</li>
                        <li><strong>过安全清单</strong>：对照《MCP 安全与生产实践》逐条自查后才接入正式 Agent。</li>
                        </ol>
                        <h2>立即上手</h2>
                        <p>打开「代码沙箱」旁的 <strong>MCP 开发台</strong>，选 stdio 模式，命令填 <code>python</code>、参数填你写好的 server 脚本路径（参考上一课的 FastMCP 示例），点连接 —— 你的 Server 已经在网页里跑起来了。</p>
                        <blockquote>调试台与课程配合的意义：协议知识（86-87 课）+ 动手实现（88 课）+ 可视化调试（本课）= 完整的 MCP 开发闭环。</blockquote>
                        """)
        );
    }
}
