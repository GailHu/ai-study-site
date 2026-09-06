package top.mengbaihe.langchainlearning.config;

import top.mengbaihe.langchainlearning.entity.Lesson;

import java.util.List;

/**
 * 第五批知识库种子内容：6 篇 OpenClaw 课程（orderIndex 48-53）。
 * OpenClaw：开源、本地优先的个人 AI 助手（原 Clawdbot / Moltbot）。
 */
final class SeedLessonsOpenClaw {

    private SeedLessonsOpenClaw() {
    }

    static List<Lesson> all() {
        return List.of(
                new Lesson("OpenClaw 是什么：跑在你电脑上的全天候 AI 助手", "OpenClaw 实战", 48, "入门", """
                        认识火出圈的开源项目 OpenClaw（原 Clawdbot/Moltbot）：本地优先的个人 AI 助手，为什么它让大模型从"会聊"变成"会干活"。""",
                        """
                        <h2>一句话理解</h2>
                        <p>OpenClaw 是一个<strong>开源、本地优先</strong>的个人 AI 助手框架（前身 Clawdbot → Moltbot → OpenClaw）：它跑在你自己的电脑/服务器上，通过 Gateway 接入 WhatsApp、Telegram、Discord 等聊天渠道，让你在任何消息软件里随时随地指挥一个能<strong>操作文件、跑终端命令、控制浏览器、执行定时任务</strong>的 AI Agent。</p>
                        <h2>和云端助手（如 ChatGPT App）的本质区别</h2>
                        <ul>
                        <li><strong>数据不出门</strong>：本地优先设计，文件、日历、聊天记录都在你自己机器上；</li>
                        <li><strong>有手有脚</strong>：不只对话，还能真正执行动作（写文件、跑脚本、抓网页）；</li>
                        <li><strong>模型随便换</strong>：可接 Claude / GPT / 国产模型（GLM、MiniMax 等）甚至本地模型；</li>
                        <li><strong>渠道随便接</strong>：WhatsApp / Telegram / Discord / Slack / iMessage / 网页聊天，一个助手全打通。</li>
                        </ul>
                        <h2>它和 LangChain 是什么关系</h2>
                        <p>两者是同一浪潮的两朵浪花：<strong>LangChain 教你造 Agent</strong>（框架，自己写编排逻辑）；<strong>OpenClaw 是造好的 Agent</strong>（产品级开箱即用，靠 Skills 扩展）。学完本站 Agent 课程再看 OpenClaw，会发现它的 Gateway/Skills/工具体系全是熟悉概念的工程化落地。</p>
                        <h2>典型玩法</h2>
                        <ul>
                        <li>在 Telegram 里发条消息，让家里的服务器帮你总结今天的新闻；</li>
                        <li>每天早上 8 点定时把日历和待办汇总发到 WhatsApp；</li>
                        <li>让助手盯梢一个网页价格变化并主动通知你。</li>
                        </ul>
                        """),
                new Lesson("架构解析：Gateway 网关与消息渠道", "OpenClaw 实战", 49, "中级", """
                        拆解 OpenClaw 的核心枢纽 Gateway：统一接入多渠道、WebSocket 多端协同与安全认证设计。""",
                        """
                        <h2>Gateway：整个系统的"神经中枢"</h2>
                        <p>OpenClaw 的核心是一个<strong>长期运行的 Gateway 网关进程</strong>：上游连接各聊天渠道，下游调度 Agent 与工具，本身以 WebSocket 协议对外服务，实现多端（手机、电脑、服务器）协同控制同一个助手。</p>
                        <pre><code>WhatsApp(Baileys) ─┐
Telegram(grammY)  ─┤                     ┌─ Agent（模型推理）
Discord/Slack     ─┼─→ Gateway 网关 ─→ ┼─ 内置工具（文件/终端/浏览器）
iMessage/WebChat  ─┘    (WebSocket)      └─ Skills（技能扩展）</code></pre>
                        <h2>渠道接入方式</h2>
                        <ul>
                        <li><strong>WhatsApp</strong>：通过 Baileys 协议（非官方 API，扫码配对，类似 WhatsApp Web）；</li>
                        <li><strong>Telegram</strong>：官方 Bot API（grammY 框架），创建 Bot 拿 Token 填配置即可 —— <strong>国内用户首选，最稳</strong>；</li>
                        <li>Discord / Slack / Signal / iMessage / 网页聊天（WebChat）各有对应渠道插件。</li>
                        </ul>
                        <h2>安全模型：三条红线</h2>
                        <ul>
                        <li><strong>allowFrom 白名单</strong>：配置里限定哪些用户能指挥助手（<code>channels.telegram.allowFrom</code>），陌生私信一律拒绝 —— 第一次私聊还需要你手动批准；</li>
                        <li><strong>本地边界</strong>：Gateway 只监听你配置的地址，默认不暴露公网；</li>
                        <li><strong>警惕提示注入</strong>：消息渠道是不可信输入源，别人发的消息可能试图诱导你的助手执行危险操作 —— 白名单 + 最小权限工具配置是基本防线。</li>
                        </ul>
                        <blockquote>对比本站实战课《客服工单路由》：<code>allowFrom</code> 白名单本质上就是入口层的"意图路由 + 权限过滤"，思想完全一致。</blockquote>
                        """),
                new Lesson("安装部署：十分钟跑通第一个助手", "OpenClaw 实战", 50, "入门", """
                        从安装 Gateway、配置模型到接入 Telegram，十分钟搭好一个能随时对话的个人助手。""",
                        """
                        <h2>准备与安装</h2>
                        <p>前置要求：Node.js 22+。一条命令安装：</p>
                        <pre><code>npm install -g openclaw@latest
openclaw onboard        # 交互式引导：配模型、选渠道</code></pre>
                        <h2>配置模型</h2>
                        <p>引导向导里选择模型提供商。支持 Claude 订阅、OpenAI、OpenAI 兼容接口（国产模型如智谱 GLM、MiniMax 都走这条路）以及本地模型（Ollama）。国内网络环境建议直接用 OpenAI 兼容的国产模型：</p>
                        <pre><code># 配置文件示例（~/.openclaw/ 下）
# 设置 base_url 指向兼容接口 + 对应 api-key 即可</code></pre>
                        <h2>接入 Telegram（推荐渠道）</h2>
                        <ol>
                        <li>在 Telegram 找 @BotFather 创建 Bot，拿到 Token；</li>
                        <li>把 Token 写进配置（或环境变量），并设置 <code>allowFrom</code> 白名单为你的 Telegram 用户名；</li>
                        <li>启动 Gateway：<code>openclaw gateway</code>；</li>
                        <li>在 Telegram 给 Bot 发第一条私信，按提示<strong>批准配对</strong>。</li>
                        </ol>
                        <p>完成后，你在 Telegram 里说的话就会由你配置的模型驱动助手来回复 —— 它已经能使用内置工具（读文件、跑命令）帮你干活了。</p>
                        <h2>常见坑</h2>
                        <ul>
                        <li>国内网络连不上模型 API → 用兼容接口的国产模型或配置代理；</li>
                        <li>WhatsApp 扫码后掉线 → Baileys 是非官方协议，重扫即可，重要场景用 Telegram；</li>
                        <li>忘了配 allowFrom → 任何人私聊都能指挥你的助手，<strong>务必第一时间配置</strong>。</li>
                        </ul>
                        """),
                new Lesson("Skills 技能系统：让助手自我进化", "OpenClaw 实战", 51, "中级", """
                        深入 OpenClaw 最出圈的设计——Skills：用 Markdown 教会 Agent 新本领，甚至让它自己给自己写技能。""",
                        """
                        <h2>Skills 的本质：一份说明书</h2>
                        <p>Skill 不是代码插件，而是一个<strong>目录 + Markdown 指令文件</strong>：</p>
                        <pre><code>my-skill/
└── SKILL.md      ← 带有 YAML frontmatter 的说明文档</code></pre>
                        <pre><code>---
name: weather-report
description: 查询并总结指定城市天气
---
# 使用时机：用户问天气或要求晨间播报时
# 步骤：
# 1. 调用内置的 fetch 工具访问天气 API
# 2. 提取温度、降水与未来三天趋势
# 3. 用三句话总结，先结论后细节</code></pre>
                        <p>Gateway 把所有可用 Skills 的名称与描述放进 Agent 的系统提示；Agent 判断当前任务命中某个 Skill 时，读取该 SKILL.md 并按说明行动。<strong>本质就是"提示词 + 流程说明书"的按需加载</strong> —— 与本站《Prompt Templates》课程讲的"给模型流程指令"同源。</p>
                        <h2>开放标准：AgentSkills</h2>
                        <p>Skill 采用 Anthropic 提出的 <strong>AgentSkills 标准</strong>格式，因此为 Claude Code 等其他 AI 编程工具写的技能，稍作调整就能给 OpenClaw 用 —— 社区技能库已有数千个。</p>
                        <h2>自我进化：让 AI 自己写 Skill</h2>
                        <p>最有意思的玩法：当助手发现某类任务反复出现且没有对应技能时，直接让它<strong>自己编写 SKILL.md 存入技能目录</strong> —— 下次自动生效。这就是"自我进化"的含义：技能库是活的，越用越懂你。</p>
                        <h2>写好 Skill 的要点</h2>
                        <ul>
                        <li><strong>description 写清触发时机</strong>：Agent 靠它决定何时加载；</li>
                        <li>步骤编号化、可执行化，明确用什么工具、输出什么格式；</li>
                        <li>单个技能单一职责，复杂流程拆成多个 Skill 协作。</li>
                        </ul>
                        """),
                new Lesson("内置工具与定时任务：从对话到自动化", "OpenClaw 实战", 52, "中级", """
                        盘点 OpenClaw 的内置工具箱与 Cron 定时任务，把助手从"随叫随到"升级为"主动服务"。""",
                        """
                        <h2>内置工具箱（约 25 个）</h2>
                        <ul>
                        <li><strong>文件系统</strong>：读写文件、列目录 —— 让它帮你整理文档、写报告；</li>
                        <li><strong>终端（Shell）</strong>：执行命令 —— 跑脚本、装依赖、查系统状态；</li>
                        <li><strong>浏览器控制</strong>：打开网页、截图、抽取内容 —— 查资料、盯页面变化；</li>
                        <li><strong>消息渠道</strong>：主动给你发消息 —— 完成任务后汇报；</li>
                        <li><strong>子 Agent / 会话管理</strong>：多任务并行处理。</li>
                        </ul>
                        <p>这套工具体系对应本站《Tool Calling》课的模型：工具 = 名称 + 描述 + 参数 schema，模型"点菜"、框架执行 —— OpenClaw 只是把这些工具预置好了。</p>
                        <h2>Cron 定时任务：主动服务的起点</h2>
                        <pre><code># 例：每天 8 点把日历与天气晨报发到 Telegram
"/job 每天早上 8 点，读取我的日历和今日天气，"
 "整理成 5 句话晨报发给我"     ← 直接用自然语言配置</code></pre>
                        <p>典型自动化场景：晨间简报、定时盯梢网页、周期性备份提醒、每周工作量统计。定时任务 + 消息渠道的组合，让助手从"你找它"变成"它找你"。</p>
                        <h2>自动化任务的设计守则</h2>
                        <ul>
                        <li><strong>输出确定性</strong>：定时任务的提示词要规定输出格式与长度，避免每次风格漂移；</li>
                        <li><strong>失败兜底</strong>：要求任务失败时也发消息说明原因，而不是静默失败；</li>
                        <li><strong>权限最小化</strong>：定时任务里的工具只用必需的几个，尤其慎用终端写操作。</li>
                        </ul>
                        """),
                new Lesson("实战：打造你的全天候学习秘书", "OpenClaw 实战", 53, "高级", """
                        综合运用 Gateway、Skills 与 Cron，打造一个每天主动推送学习计划、能答疑、会跟踪进度的私人学习助手。""",
                        """
                        <h2>需求与蓝图</h2>
                        <p>目标：一个住在 Telegram 里的学习秘书 —— 每天早上推送学习计划、白天随问随答、晚上总结当日进度。拆解为三块能力：</p>
                        <pre><code>晨间推送  = Cron 定时 + 文件工具（读进度）+ 渠道工具（发消息）
随问随答  = Skills（学习答疑流程）+ 模型能力
晚间总结  = Cron + 进度文件 diff + 渠道推送</code></pre>
                        <h2>第一步：用文件记录学习状态</h2>
                        <p>让助手维护一个 <code>progress.json</code>（今天学了什么、明天计划什么），所有任务围绕这份"状态文件"工作 —— 简单、可审计、可手动修改。</p>
                        <h2>第二步：写一个学习秘书 Skill</h2>
                        <pre><code>---
name: study-secretary
description: 用户咨询学习计划、提问课程内容或要求总结进度时使用
---
# 步骤：
# 1. 读取 progress.json 了解当前进度
# 2. 计划类问题：按"先基础后进阶"排序推荐，一次只推 1-2 项
# 3. 答疑后追加："已记入进度"并更新 progress.json
# 4. 输出保持 5 句话以内</code></pre>
                        <h2>第三步：配置两条 Cron</h2>
                        <ul>
                        <li>早上 8:00：读 progress.json + 天气，生成"今日学习安排"推送；</li>
                        <li>晚上 22:00：对比当天 progress.json 变化，生成"今日学习小结"推送，并给出明日建议。</li>
                        </ul>
                        <h2>安全与体验收尾</h2>
                        <ul>
                        <li><code>allowFrom</code> 只留自己；Gateway 不暴露公网；</li>
                        <li>给 Skill 加"不确定就说不确定"的约束，减少幻觉；</li>
                        <li>跑一周后让它<strong>自己总结哪些指令总被误解</strong>，改写 SKILL.md —— 你已经拥有一个会自我进化的助手了。</li>
                        </ul>
                        <blockquote>至此本站全部课程完结：从 Prompt 到 Agent，从 LangChain 到 OpenClaw —— 去造一个真正属于你的 AI 助手吧 🎉</blockquote>
                        """)
        );
    }
}
