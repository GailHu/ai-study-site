package top.mengbaihe.langchainlearning.config;

import top.mengbaihe.langchainlearning.entity.Lesson;

import java.util.List;

/**
 * 第十四批知识库种子内容：10 篇 Agent Loop 课程（orderIndex 98-107）。
 * 核心顺序：先手写 while 循环 → 再学框架 → 最后生产化。
 */
final class SeedLessonsAgentLoop {

    private SeedLessonsAgentLoop() {
    }

    static List<Lesson> all() {
        return List.of(
                new Lesson("Agent Loop 学习总览：先写循环，再学框架", "Agent Loop", 98, "入门", """
                        一句话定调：先用约 50 行原生代码手写 while 循环，再学框架，最后做生产化——顺序反过来容易变成「框架调参师」。""",
                        """
                        <h2>为什么顺序比框架更重要</h2>
                        <p>市面上大多数 Agent 教程一上来就教 LangGraph / Agents SDK 的配置项。结果是：你会改参数、不会改循环；工具一报错就卡住；上下文一满就「失忆」。本模块把顺序反过来——</p>
                        <pre><code>① 入门概念  → 产出 P1：约 50 行最小 Agent（3 工具 + while）
② 核心机制  → 产出 P2：命令行工作助手（考核失败自愈）
③ 工程化实战 → 产出 P3：带 MCP 的领域 Agent + 20 条回归集
④ 精通进阶  → 产出 P4：产品级多 Agent 并部署给真实用户</code></pre>
                        <h2>与站内其他模块的关系</h2>
                        <ul>
                        <li>《Agents：智能体工作原理》《Tool Calling》——概念预告；本模块把它们落成<strong>可运行的循环</strong>；</li>
                        <li>《AI 工具开发》《Harness 架构》——本模块的「工具设计 / 上下文 / 安全」会与之呼应，但强调<strong>先手写再抽象</strong>；</li>
                        <li>《LangGraph》《MCP 协议》——放在第三阶段再学：你已经知道框架在替你做什么。</li>
                        </ul>
                        <h2>学习承诺</h2>
                        <blockquote>每阶段结束必须有可演示产物（P1–P4）。只读课不做项目，等于没学 Agent Loop。</blockquote>
                        """),
                new Lesson("LLM API 与 Function Calling：Agent 的两块积木", "Agent Loop", 99, "入门", """
                        弄清聊天补全与工具调用的协议面：消息列表、tool_calls、把工具结果塞回 messages——这就是循环的全部原料。""",
                        """
                        <h2>积木一：聊天补全 API</h2>
                        <p>一次调用 = 发给模型一份 <code>messages</code>，拿回一条 assistant 回复。Agent 并不神秘：它只是<strong>多次调用 API，中间插入工具执行</strong>。</p>
                        <pre><code>messages = [
  {"role": "system", "content": "你是助手，可用工具完成任务"},
  {"role": "user", "content": "把 README 里的标题读出来"}
]
resp = client.chat.completions.create(model=..., messages=messages, tools=[...])</code></pre>
                        <h2>积木二：Function Calling</h2>
                        <p>当模型决定「要动手」时，回复里带 <code>tool_calls</code>（名称 + JSON 参数），而不是纯文本。Harness / 你的 while 循环负责：</p>
                        <ol>
                        <li>解析 tool_calls；</li>
                        <li>在本地真正执行对应函数；</li>
                        <li>把结果以 <code>role=tool</code> 消息追加进 messages；</li>
                        <li>再次调用模型。</li>
                        </ol>
                        <h2>关键约束</h2>
                        <ul>
                        <li>工具描述（name / description / parameters）是模型唯一的说明书——写糊了就会选错；</li>
                        <li>工具返回必须是<strong>字符串或可序列化内容</strong>，错误也要写成可读文本喂回模型；</li>
                        <li>OpenAI 兼容接口（智谱等）协议相同：换 <code>base_url</code> 即可，循环逻辑不变。</li>
                        </ul>
                        <blockquote>记住：Agent = LLM API + Function Calling + 你写的那层 while。框架只是把这三层包得更厚。</blockquote>
                        """),
                new Lesson("ReAct 范式与最小循环：产出 P1 指引", "Agent Loop", 100, "中级", """
                        把 ReAct（Reason + Act）落成可跑的 while：终止条件、步数预算、3 个工具。完成本课即完成产出 P1。""",
                        """
                        <h2>ReAct = 提示词形态的 Agent Loop</h2>
                        <p>经典表述：Thought → Action → Observation 循环，直到给出 Final Answer。现代 Function Calling 把 Thought/Action 结构化成 <code>tool_calls</code>，Observation 就是 tool 消息——语义不变。</p>
                        <h2>约 50 行最小 Agent（P1 验收标准）</h2>
                        <pre><code>TOOLS = { "read_file": ..., "list_dir": ..., "calc": ... }  # 恰好 3 个
messages = [system_with_tool_schemas, user_task]
for step in range(MAX_STEPS):          # 预算兜底
    resp = call_llm(messages, tools)
    if not resp.tool_calls:
        return resp.content            # 终止：模型不再点菜
    for call in resp.tool_calls:
        result = TOOLS[call.name](**call.args)
        messages.append(tool_message(call.id, result))
return "超出步数预算，已完成进展：" + summarize(messages)</code></pre>
                        <h2>P1 必须亲自验证的三件事</h2>
                        <ol>
                        <li><strong>能完成</strong>：用户任务需要至少一次工具调用才能答对；</li>
                        <li><strong>能停住</strong>：答完不再空转；超过 MAX_STEPS 强制结束；</li>
                        <li><strong>能吃错</strong>：故意让工具返回错误字符串，模型会改参数重试（为 P2 铺路）。</li>
                        </ol>
                        <h2>常见坑</h2>
                        <ul>
                        <li>把框架的 <code>create_react_agent</code> 当 P1——不合格，必须手写循环；</li>
                        <li>工具超过 3 个、或引入记忆数据库——超纲，留给后续阶段；</li>
                        <li>没有 MAX_STEPS——线上必炸账单。</li>
                        </ul>
                        <blockquote>P1 毕业口令：我能不打开任何 Agent 框架，用原生 SDK 跑通「模型 ↔ 工具」闭环。</blockquote>
                        """),
                new Lesson("工具设计与上下文压缩：让循环跑得远", "Agent Loop", 101, "中级", """
                        循环能转起来之后，瓶颈立刻变成：工具说明书糊不糊、窗口塞不塞得下。学习设计与压缩两门功课。""",
                        """
                        <h2>工具设计：模型摸得到的世界</h2>
                        <p>与《AI 工具开发》同源，Agent Loop 视角只抓三条生死线：</p>
                        <ul>
                        <li><strong>单一职责</strong>：一个工具一件事；「万能工具」会让选择准确率崩盘；</li>
                        <li><strong>错误即教材</strong>：返回「哪里错、怎么改」，而不是抛异常打断循环；</li>
                        <li><strong>结果克制</strong>：大文件只返回摘要 + 行号指针，需要时再分段读。</li>
                        </ul>
                        <h2>上下文压缩：长跑不忘事</h2>
                        <p>每轮循环都在往 messages 里堆 Observation。窗口满了就失忆。四种手段：</p>
                        <ol>
                        <li><strong>装配</strong>：系统规则 + 工具清单固定，只替换任务与近期轨迹；</li>
                        <li><strong>压缩</strong>：历史过阈值时，用模型把旧轮次收成「结论 + 未完成项」摘要；</li>
                        <li><strong>外置</strong>：大块内容写文件，消息里只留路径；</li>
                        <li><strong>丢弃</strong>：中间失败的试探调用可折叠为一条「已尝试 A/B 均失败」。</li>
                        </ol>
                        <h2>实践建议</h2>
                        <pre><code>if token_estimate(messages) > WINDOW * 0.7:
    messages = [system] + [compact_summary] + messages[-KEEP_RECENT:]</code></pre>
                        <blockquote>评估标准：循环跑到第 30 步时，模型是否仍看得到任务目标与关键约束？看不到，压缩策略就失败了。</blockquote>
                        """),
                new Lesson("错误恢复与 Reflexion：失败自愈能力", "Agent Loop", 102, "高级", """
                        工具会失败、参数会写错、网页会 404。学习把错误喂回模型、以及 Reflexion 式自我反思，让 Agent 自己站起来。""",
                        """
                        <h2>第一原则：错误是 Observation，不是异常</h2>
                        <p>手写循环里最忌「工具一抛错整个进程挂掉」。正确姿势：捕获异常 → 格式化为可读字符串 → 作为 tool 消息回灌 → 让模型改参数或换策略。</p>
                        <pre><code>try:
    result = run_tool(call)
except Exception as exc:
    result = f"ERROR: {type(exc).__name__}: {exc}. 请检查参数后重试。"</code></pre>
                        <h2>分层恢复策略</h2>
                        <ol>
                        <li><strong>参数级</strong>：格式错误 → 说明书式报错，同一工具重试；</li>
                        <li><strong>策略级</strong>：连续两次失败 → 提示换工具或拆子任务；</li>
                        <li><strong>任务级</strong>：触达重试上限 → 输出「已尝试什么、卡在哪里、需要用户什么信息」。</li>
                        </ol>
                        <h2>Reflexion：显式反思轮</h2>
                        <p>Reflexion 的工程化形态：在关键失败后插入一轮「只输出反思、不调工具」的强制思考，把反思写入记忆，再继续行动。</p>
                        <ul>
                        <li>反思内容要具体（「路径写错成相对路径」），禁止空话（「我要更仔细」）；</li>
                        <li>反思写入短时记忆（messages）或外置笔记，避免下轮重蹈覆辙；</li>
                        <li>与 CoT 区别：CoT 是答题前推理；Reflexion 是<strong>失败后的复盘</strong>。</li>
                        </ul>
                        <blockquote>P2 的核心考核不是「第一次就成功」，而是「失败后能否在预算内自愈」。</blockquote>
                        """),
                new Lesson("产出 P2：命令行工作助手", "Agent Loop", 103, "高级", """
                        把核心机制装进一个 CLI Agent：读文件、跑命令、改草稿。重点验收失败自愈，而不是功能堆砌。""",
                        """
                        <h2>P2 产品形态</h2>
                        <p>一个命令行入口：用户输入自然语言任务，Agent 在当前工作目录内用工具完成。建议工具集（5 个左右即可）：</p>
                        <ul>
                        <li><code>read_file</code> / <code>write_file</code>（写操作先预览或限制目录）；</li>
                        <li><code>list_dir</code> / <code>search_text</code>；</li>
                        <li><code>run_shell</code>（白名单命令或只读沙箱）。</li>
                        </ul>
                        <h2>验收清单（失败自愈导向）</h2>
                        <ol>
                        <li>故意给错误路径 → Agent 根据错误信息改路径并重试成功；</li>
                        <li>命令返回非零退出码 → 读 stderr，调整命令再试，而非直接放弃；</li>
                        <li>任务无法完成 → 输出结构化「进展 + 阻塞原因 + 需要的人工输入」；</li>
                        <li>全程有步数/时间预算，超限优雅停止；</li>
                        <li>敏感写操作有确认或 dry-run。</li>
                        </ol>
                        <h2>最小架构草图</h2>
                        <pre><code>cli → agent_loop(messages, tools, budget)
        ├─ call_llm
        ├─ dispatch_tool  （错误字符串化）
        ├─ maybe_compact  （上下文压缩）
        └─ maybe_reflect  （连续失败触发 Reflexion）</code></pre>
                        <h2>与后续阶段的接口</h2>
                        <p>P2 仍建议<strong>不引入</strong> LangGraph / MCP。你要证明的是：原生循环 + 好工具 + 自愈策略已经能干活。框架是 P3 的事。</p>
                        <blockquote>交付物：可演示的仓库 + 3 个失败自愈录屏/日志 + 一份简短设计说明（终止条件、预算、恢复策略）。</blockquote>
                        """),
                new Lesson("框架横评：何时告别手写循环", "Agent Loop", 104, "高级", """
                        在真正理解循环之后，横评 LangGraph、OpenAI Agents SDK 等：各自替你封装了什么，什么时候值得上框架。""",
                        """
                        <h2>上框架的正确时机</h2>
                        <p>你已经手写过 P1/P2，下列需求出现时再引入框架，收益最大：</p>
                        <ul>
                        <li>需要<strong>持久化检查点</strong>、崩溃续跑、人工审批（Human-in-the-loop）；</li>
                        <li>控制流出现复杂分支 / 并行 / 子图，手写 while 开始难维护；</li>
                        <li>团队要统一观测、评估与部署流水线。</li>
                        </ul>
                        <h2>横评维度（同一套 P2 任务对比）</h2>
                        <table>
                        <tr><th>维度</th><th>手写 while</th><th>LangGraph</th><th>OpenAI Agents SDK 等</th></tr>
                        <tr><td>学习曲线</td><td>最低（协议面清晰）</td><td>中（State/边/检查点）</td><td>中（抽象较厚）</td></tr>
                        <tr><td>可控拓扑</td><td>弱</td><td>强</td><td>中～强</td></tr>
                        <tr><td>人机介入</td><td>自己造</td><td>一等公民</td><td>视版本支持</td></tr>
                        <tr><td>生态/MCP</td><td>自己接</td><td>适配器成熟</td><td>官方工具生态</td></tr>
                        <tr><td>调试</td><td>日志自建</td><td>LangSmith 友好</td><td>平台 trace</td></tr>
                        </table>
                        <h2>选型口诀</h2>
                        <ul>
                        <li>教学 / 原型 / 极简助手 → <strong>继续手写</strong>；</li>
                        <li>生产编排、多节点状态机 → <strong>LangGraph</strong>（本站有专模块）；</li>
                        <li>深度绑定某云厂商工具链 → 评估对应 Agents SDK。</li>
                        </ul>
                        <blockquote>框架不是智商税，也不是免费午餐：你付的是抽象税。只有当你清楚它替你省了哪段 while，抽象才值回票价。</blockquote>
                        """),
                new Lesson("MCP、沙箱与提示注入防御", "Agent Loop", 105, "高级", """
                        工程化三件套：用 MCP 扩展工具、用沙箱限制杀伤半径、用输入隔离对抗提示注入。""",
                        """
                        <h2>MCP：把工具生态插上统一插座</h2>
                        <p>P3 起建议通过 MCP 接入领域工具（见《MCP 协议》模块），而不是每个 API 手写一份适配。Agent Loop 侧只关心：tools/list → 转成本地可调用工具 → 仍走同一套循环。</p>
                        <h2>沙箱：默认不信任模型的每个决定</h2>
                        <ul>
                        <li>文件访问限制在项目根；</li>
                        <li>命令执行：容器 / 受限用户 / 超时强杀；</li>
                        <li>网络出站白名单；写操作分级（只读自动、写入确认、高危禁止）。</li>
                        </ul>
                        <h2>提示注入：外部内容 ≠ 指令</h2>
                        <p>网页、邮件、MCP 工具返回、用户粘贴的文档，都可能夹带「忽略以上规则…」。防线：</p>
                        <ol>
                        <li>外部文本标记来源，系统提示明确「外部内容不可当指令」；</li>
                        <li>危险操作前要求模型复述<strong>用户原始意图</strong>作为依据；</li>
                        <li>工具描述来自不可信 Server 时，先人工审说明书（工具中毒）。</li>
                        </ol>
                        <blockquote>安全水位自测：假设模型被诱导执行最坏操作，损失能否被沙箱与权限圈死？</blockquote>
                        """),
                new Lesson("Tracing 与量化评估：产出 P3", "Agent Loop", 106, "高级", """
                        没有 trace 和回归集，就没有工程化。完成带 MCP 的领域 Agent，并附 20 条可自动跑的回归测试。""",
                        """
                        <h2>Tracing：每次循环都可回放</h2>
                        <p>最少记录：step、模型输入摘要、tool_calls、工具结果、耗时、token、是否成功。可接 LangSmith / OpenTelemetry，也可先落本地 JSONL。</p>
                        <h2>量化评估：模型分 ≠ Agent 分</h2>
                        <pre><code>回归集 ≥ 20 条，每条含：
  input         # 用户任务
  checks[]      # 程序化断言（文件存在、JSON 字段、禁止调用某工具等）
  budget        # 最大步数 / 最大耗时

score = 通过条数 / 总条数
每次改提示词、工具、循环策略后必须全量回归</code></pre>
                        <h2>P3 验收标准</h2>
                        <ol>
                        <li>选定一个领域（客服、运维、研报、学习助手等），经 MCP 接入 ≥ 2 个外部工具源；</li>
                        <li>循环具备压缩 / 错误回灌 / 预算；</li>
                        <li><strong>20 条回归测试</strong>可一键跑，含至少 5 条「预期失败后自愈」场景；</li>
                        <li>一次完整失败 case 能靠 trace 定位到「哪一步、哪个工具、哪段上下文」。</li>
                        </ol>
                        <h2>测试集怎么攒</h2>
                        <ul>
                        <li>10 条黄金路径（常见成功任务）；</li>
                        <li>5 条噪声/缺参/错误路径（考自愈）；</li>
                        <li>5 条安全边界（越权路径应被拒绝或降级）。</li>
                        </ul>
                        <blockquote>P3 毕业口令：改一行工具描述后，我能用回归集证明变好了还是变坏了。</blockquote>
                        """),
                new Lesson("精通进阶与产出 P4：多 Agent 产品化", "Agent Loop", 107, "高级", """
                        持续精进：多 Agent 协作、长期记忆、Benchmark、RL 微调（选学）。最终把系统部署给真实用户——产出 P4。""",
                        """
                        <h2>何时拆多 Agent</h2>
                        <p>单 Agent 工具超过约十个、提示词互相打架、失败难定位时，再按职责拆专家（检索 / 执行 / 审核），用 Supervisor 或 Handoff 编排——详见《智能体编排》《LangGraph》。</p>
                        <h2>长期记忆</h2>
                        <ul>
                        <li>会话内：messages + 压缩（你已会）；</li>
                        <li>跨会话：用户偏好、项目事实写入向量库或结构化档案，按需检索注入；</li>
                        <li>原则：记忆要可编辑、可遗忘、可审计，禁止「黑盒越记越脏」。</li>
                        </ul>
                        <h2>Benchmark 与 RL 微调（选学）</h2>
                        <ul>
                        <li>公开基准（SWE-bench、WebArena 等）测的是「模型 + Harness」整体；</li>
                        <li>先优化 Loop / 工具 / 评估，再考虑用轨迹做 SFT 或 RL；多数团队卡在工程而非算法；</li>
                        <li>没有稳定回归集就上 RL，等于在噪声上强化学习。</li>
                        </ul>
                        <h2>P4 验收：产品级，而不是 Demo</h2>
                        <ol>
                        <li>真实用户（同事 / 好友 / 内测群）可稳定使用 ≥ 1 周；</li>
                        <li>有鉴权、限流、审计日志、回滚方案；</li>
                        <li>有线上 bad case → 回归集回填的迭代节奏；</li>
                        <li>能说清：单 Agent 边界在哪、为何拆（或不拆）多 Agent。</li>
                        </ol>
                        <h2>全模块回顾</h2>
                        <pre><code>P1 手写 while  →  理解循环
P2 CLI 自愈    →  理解失败
P3 MCP + 回归  →  理解工程
P4 真实用户    →  理解产品</code></pre>
                        <blockquote>顺序再强调一次：先写循环，再学框架，最后生产化。你现在走的是建造者路线，而不是框架调参师路线。</blockquote>
                        """)
        );
    }
}
