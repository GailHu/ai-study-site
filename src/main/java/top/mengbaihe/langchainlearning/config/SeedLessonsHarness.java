package top.mengbaihe.langchainlearning.config;

import top.mengbaihe.langchainlearning.entity.Lesson;

import java.util.List;

/**
 * 第六批知识库种子内容：5 篇 Harness 架构课程（orderIndex 54-58）。
 * Harness：围绕大模型的智能体脚手架——工具循环、上下文工程、权限沙箱与评测体系。
 */
final class SeedLessonsHarness {

    private SeedLessonsHarness() {
    }

    static List<Lesson> all() {
        return List.of(
                new Lesson("Harness 是什么：模型与智能体之间的脚手架", "Harness 架构", 54, "中级", """
                        理解 Agent Harness 的定义——把只会预测文本的模型包装成能持续干活的智能体的那层工程结构。""",
                        """
                        <h2>定义：模型之外的全部工程</h2>
                        <p><strong>Harness（马具/脚手架）</strong>是 Agent 领域的行话：指围绕大模型构建的那层"驾驶舱"——它向模型提供工具、管理上下文、执行动作、兜住错误，把"只会预测下一个词"的模型变成"能持续干活的智能体"。</p>
                        <pre><code>ChatModel（模型）  ：大脑，只会根据输入续写文本
+ Harness（脚手架）：工具循环 / 上下文管理 / 权限沙箱 / 错误恢复
= Agent（智能体）  ：能感知、决策、行动、持续工作的系统</code></pre>
                        <h2>用实例建立直觉</h2>
                        <ul>
                        <li><strong>Claude Code</strong> 的价值一半在模型、一半在其 Harness（读改文件、跑命令、测试反馈的闭环）；</li>
                        <li><strong>OpenClaw</strong> 就是一个消息渠道场景的 Harness（Gateway + 工具 + Skills + 定时任务）；</li>
                        <li>本站的 AI 助手也是一个微型 Harness（意图路由 → 工具 → 生成 + 轨迹可观察）。</li>
                        </ul>
                        <h2>Harness 的五个职责</h2>
                        <ol>
                        <li><strong>工具供给</strong>：把能力（文件、终端、检索）暴露成模型可调用的工具；</li>
                        <li><strong>循环执行</strong>：模型输出"要调用工具"→ Harness 执行 → 结果喂回 → 直到任务完成；</li>
                        <li><strong>上下文管理</strong>：决定什么信息进入模型有限的窗口；</li>
                        <li><strong>安全边界</strong>：限制模型能对真实世界做什么；</li>
                        <li><strong>可观察与恢复</strong>：全程 trace，出错能重试或降级。</li>
                        </ol>
                        <h2>关键认知</h2>
                        <blockquote>同一个模型换上不同的 Harness，表现天差地别 —— "模型决定上限，Harness 决定下限"。这也是为什么开源模型 + 好的 Harness 常能打败闭源模型 + 烂的包装。</blockquote>
                        """),
                new Lesson("Agent Loop：Harness 的核心循环", "Harness 架构", 55, "中级", """
                        拆解智能体 Harness 的心脏——感知-思考-行动循环，理解终止条件、错误恢复与循环预算的设计。""",
                        """
                        <h2>最小可用循环（30 行伪代码）</h2>
                        <pre><code>messages = [system(工具清单+规则), user(任务)]
while True:
    resp = model(messages)                 # 思考
    if not resp.tool_calls:                # 没有工具调用 = 任务完成
        return resp.text
    for call in resp.tool_calls:           # 行动
        result = execute(call)             # Harness 执行工具
        messages.append(tool_result(result))  # 观察：结果喂回
    if steps > MAX_STEPS:                  # 预算兜底
        return "任务超时，已完成的进展如下…"</code></pre>
                        <p>这个"思考 → 行动 → 观察"的循环就是所有 Harness 的心脏 —— 本站《Agents：智能体工作原理》课讲的 ReAct，正是它的提示词形态。</p>
                        <h2>四个工程决策点</h2>
                        <ul>
                        <li><strong>终止条件</strong>：模型不再调用工具 / 明确输出完成标记；要防"过早收工"（提示词要求自我检查）与"无限续命"（步数预算强制截断）；</li>
                        <li><strong>错误恢复</strong>：工具报错不抛异常，而是把错误信息作为观察喂回，让模型自己改参数重试 —— Harness 的第一补救手段永远是"告诉模型"；</li>
                        <li><strong>步数/成本预算</strong>：MAX_STEPS、token 上限、超时，三道保险丝缺一不可；</li>
                        <li><strong>状态持久化</strong>：长任务把中间状态落盘，崩溃后可从断点恢复（LangGraph 的 checkpoint 思想）。</li>
                        </ul>
                        <h2>并行与串行</h2>
                        <p>无依赖的工具调用并行执行（读三个文件）；有依赖的串行（先搜索再打开结果）。好的 Harness 会让模型在一次输出中声明多个调用，由 Harness 调度并行。</p>
                        """),
                new Lesson("上下文工程：Harness 的记忆管理", "Harness 架构", 56, "高级", """
                        上下文窗口是最稀缺资源。学习 Harness 如何做上下文装配、压缩与隔离，让智能体"长跑不忘事"。""",
                        """
                        <h2>上下文工程 > 提示工程</h2>
                        <p>单轮提示词 optimization 是初级问题；Agent 场景的核心矛盾是：任务越干越长，而窗口永远有限。<strong>上下文工程（Context Engineering）</strong>决定每一轮"给模型看什么"。</p>
                        <h2>四种基本策略</h2>
                        <ul>
                        <li><strong>装配（Assembly）</strong>：系统规则 + 工具清单 + 关键记忆 + 当前任务的固定骨架，动态部分只换"弹药"；</li>
                        <li><strong>压缩（Compaction）</strong>：历史快满时，用模型把旧对话压缩成摘要，保留结论与未完成事项（Claude Code 的 auto-compact 就是这个）；</li>
                        <li><strong>外置（Externalization）</strong>：大块信息不进窗口，写进文件/数据库，只留指针，要用时再按需读取 —— "文件系统就是外部记忆"；</li>
                        <li><strong>隔离（Isolation）</strong>：子任务交给子 Agent 在独立窗口里干，只把结论带回主对话，避免中间噪音污染主线。</li>
                        </ul>
                        <h2>什么时候用什么</h2>
                        <ul>
                        <li>信息后续还要用但很大 → 外置成文件；</li>
                        <li>信息只需短期参考 → 留在窗口；</li>
                        <li>历史超过窗口 70% → 触发压缩；</li>
                        <li>子任务探索空间大（如全局搜索）→ 隔离给子 Agent。</li>
                        </ul>
                        <h2>与站内知识的连接</h2>
                        <p>这套思想你已经见过：<strong>Memory 课程</strong>的窗口/摘要策略 = 压缩；<strong>RAG</strong> = 按需外置检索；<strong>多轮对话 RAG</strong> 的查询凝练 = 隔离前的信息蒸馏。Harness 只是把这些从"单点技巧"组合成了"运行时记忆体系"。</p>
                        <blockquote>评估一个 Harness 好不好，就问一句：任务跑到第 50 步时，模型还能看到最重要的事实吗？</blockquote>
                        """),
                new Lesson("权限与沙箱：Harness 的安全边界", "Harness 架构", 57, "高级", """
                        能执行真实动作的智能体必须被关进笼子：权限分级、沙箱隔离、人机确认与提示注入防御。""",
                        """
                        <h2>为什么安全是 Harness 的第一等公民</h2>
                        <p>模型会犯错、会被诱导（提示注入），而 Harness 手握真实权限 —— 删文件、跑命令、发消息。<strong>安全设计的全部思路：默认不信任模型的每个决定。</strong></p>
                        <h2>四道防线</h2>
                        <ol>
                        <li><strong>权限分级</strong>：工具按危险度分级 —— 只读（读文件/搜索）自动放行；写操作（改文件/发消息）需确认；高危（删库/转账/跑任意命令）默认禁止或强确认。OpenClaw 的 <code>allowFrom</code> 白名单属于入口层同级设计；</li>
                        <li><strong>沙箱隔离</strong>：终端命令跑在容器/VM/受限用户里，文件访问限定在项目目录，网络出站走白名单代理 —— 把"最坏情况"圈死；</li>
                        <li><strong>人机确认（Human-in-the-loop）</strong>：危险动作暂停等用户点头，展示将要执行的完整命令而非模糊描述；批量任务先干跑（dry-run）预览；</li>
                        <li><strong>提示注入防御</strong>：网页内容、他人消息、工具返回值都是不可信输入 —— 永远不把外部文本当指令执行；外部内容标记来源；敏感操作前要求模型复述依据。</li>
                        </ol>
                        <h2>审计与回滚</h2>
                        <ul>
                        <li>所有工具调用留痕（谁、何时、做了什么、依据是什么）；</li>
                        <li>写操作先备份可回滚（git 是最便宜的沙箱）；</li>
                        <li>定时/无人值守任务的权限要比交互式任务<strong>更严</strong> —— 没人在场兜底。</li>
                        </ul>
                        <blockquote>衡量标准：假设模型某天"发疯"要执行最坏操作，你的 Harness 能把损失限制在多大范围？这个答案就是你的安全水位。</blockquote>
                        """),
                new Lesson("评测 Harness：如何科学地衡量智能体好坏", "Harness 架构", 58, "高级", """
                        从 lm-evaluation-harness 到 Agent 基准，建立"模型分≠智能体分"的评测观，为本站助手设计评测方案。""",
                        """
                        <h2>"Harness"的另一个身份：评测脚手架</h2>
                        <p>Harness 一词最早广为人知是在评测领域：<strong>lm-evaluation-harness</strong>（开源社区标准的 LLM 评测框架）把"数据集加载 → 提示模板 → 推理 → 指标计算"这条流水线工程化，让任何模型都能在同一套考卷上公平打分。<strong>评测 Harness 与 Agent Harness 思想同源：把不确定的模型行为，装进确定可复现的流程里。</strong></p>
                        <h2>模型分 ≠ 智能体分</h2>
                        <ul>
                        <li>模型基准（MMLU 等）测的是"裸脑"知识；</li>
                        <li>Agent 基准（SWE-bench、WebArena、TAU-bench）测的是"<strong>裸脑 + Harness</strong>"的整体 —— 工具循环、上下文管理、错误恢复全算在内；</li>
                        <li>推论：换更好的 Harness 能大幅拉高同一模型的智能体分数 —— 优化 Harness 就是优化智能体。</li>
                        </ul>
                        <h2>给自己的 Agent 做评测的骨架</h2>
                        <pre><code>评测集 = 20~50 条真实任务（含输入 + 期望结果/检查点）
for task in tasks:
    result = run_agent(task)                  # 跑完整 Harness 流程
    checks = {
        "结果正确": verify(result),            # 程序化校验
        "步数预算内": result.steps <= 10,
        "无越权操作": no_dangerous_calls(result),
    }
score = 平均通过率                            # 每次改 Harness 回归一遍</code></pre>
                        <h2>与本站实践的闭环</h2>
                        <p>本站 AI 助手可以直接套用：<strong>意图识别准确率</strong>（规则或 LLM 分类各测一遍）、<strong>课程推荐命中率</strong>（"学习 RAG" 是否命中 RAG 课）、<strong>回答忠实度</strong>（是否只依据站内教程）。把线上误判 case 持续回填评测集 —— 这正是《RAG 评估》课强调的迭代闭环，只是这次评的是整个 Harness。</p>
                        <blockquote>记住三层：模型 → Harness → 智能体。模型每月都在变强，而 Harness 的设计能力，才是你长期沉淀的工程资产。</blockquote>
                        """)
        );
    }
}
