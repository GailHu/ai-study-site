package top.mengbaihe.langchainlearning.config;

import top.mengbaihe.langchainlearning.entity.Lesson;

import java.util.List;

/**
 * 第十三批知识库种子内容：5 篇 AI 工具开发课程（orderIndex 93-97）。
 */
final class SeedLessonsAiTools {

    private SeedLessonsAiTools() {
    }

    static List<Lesson> all() {
        return List.of(
                new Lesson("AI 工具开发总览：什么时候需要造工具", "AI 工具开发", 93, "入门", """
                        判断"该不该做成工具"的决策框架，以及好工具的五条设计原则——工具质量直接决定 Agent 上限。""",
                        """
                        <h2>为什么工具开发值得专门学</h2>
                        <p>《Harness 架构》课说过：模型决定上限，Harness 决定下限。而<strong>工具集就是 Harness 里模型直接"摸到"的世界</strong>——工具描述含糊、参数混乱、报错不友好，再强的模型也会选错、调错。工具开发是被低估的核心技能。</p>
                        <h2>该不该做成工具？三问决策</h2>
                        <ol>
                        <li>这件事模型<strong>自己做不了</strong>吗？（查实时数据、执行真实动作、精确计算 → 做工具）</li>
                        <li>做<strong>高频复用</strong>吗？（一次性任务直接在提示词里给步骤）</li>
                        <li>能<strong>圈定边界</strong>吗？（说得出输入输出、可控风险 → 做工具；说不清 → 先别做）</li>
                        </ol>
                        <h2>好工具的五条设计原则</h2>
                        <ul>
                        <li><strong>单一职责</strong>：一个工具只做一件事；"万能查询工具"会让模型选择困难；</li>
                        <li><strong>描述即接口</strong>：名称+描述+参数说明是模型唯一的"说明书"，写工具的一半精力在这里；</li>
                        <li><strong>参数简单</strong>：优先简单类型，用枚举限定选项，带默认值；</li>
                        <li><strong>错误即信息</strong>：报错返回可读的错误说明（而非抛异常），让模型能自我修正；</li>
                        <li><strong>结果克制</strong>：只返回任务需要的内容，过长的返回浪费 token 且稀释注意力。</li>
                        </ul>
                        <h2>与站内知识的连接</h2>
                        <p>本站已经渗透了这些思想：《Tool Calling》的 docstring 即描述、《意图识别》的路由、《MCP》的协议化、《客服工单》的枚举打标——本模块把它们聚拢成一套<strong>工具开发方法论</strong>，并补齐工程化细节。</p>
                        """),
                new Lesson("工具接口设计：从业务需求到参数 Schema", "AI 工具开发", 94, "中级", """
                    动手设计工具的"说明书"：参数类型、枚举、默认值、返回结构——让模型一次调对。""",
                    """
                        <h2>设计流程：先写"使用场景卡"</h2>
                        <p>动手写代码前，先回答四个问题：</p>
                        <ol>
                        <li>模型<strong>什么时候</strong>会需要它？（触发时机 → 描述）</li>
                        <li>需要<strong>哪些输入</strong>？哪些必填、哪些可默认？</li>
                        <li>返回<strong>什么内容</strong>才能支撑下一步推理？</li>
                        <li><strong>出错时</strong>模型需要什么信息来自我修正？</li>
                        </ol>
                        <h2>参数设计清单</h2>
                        <ul>
                        <li><strong>类型从简</strong>：string / number / boolean / enum 优先；嵌套对象能免则免；</li>
                        <li><strong>枚举限定</strong>：固定选项用 enum（如 status: "open" | "closed"），杜绝自由发挥；</li>
                        <li><strong>默认值兜底</strong>：可选项给默认值（page=1, limit=10）；</li>
                        <li><strong>每个参数写 description</strong>：说明格式与含义（"YYYY-MM-DD 格式的开始日期"）；</li>
                        <li><strong>ID vs 名称</strong>：优先让模型传名称，由工具内部解析 ID——模型记不住内部主键。</li>
                        </ul>
                        <h2>返回值设计</h2>
                        <ul>
                        <li>结构化（JSON）+ 简短摘要字段，避免返回整页原始数据；</li>
                        <li>列表返回带总数与分页信息（"共 47 条，显示前 10 条"），提示模型可以翻页；</li>
                        <li>关键结果放前面：模型注意力对开头更敏感。</li>
                        </ul>
                        <pre><code>@tool
def search_orders(status: str = "all", page: int = 1) -> str:
    \"\"\"按状态搜索用户的订单列表。
    status: 订单状态，可选 open(进行中)/shipped(已发货)/completed(已完成)/all
    page: 页码，从 1 开始，每页返回 10 条
    \"\"\"
    ...</code></pre>
                        <blockquote>自查法：把工具交给一个"只读说明书的新同事"——他能否不看实现就正确调用？能，说明书就合格了。</blockquote>
                        """),
                new Lesson("工具的工程质量：校验、超时、重试与可观察", "AI 工具开发", 95, "高级", """
                    工具是生产代码：输入校验、超时熔断、错误信息设计、幂等与留痕——让工具经得起模型"乱调"。""",
                    """
                        <h2>模型会"乱调"工具——这是默认假设</h2>
                        <p>幻觉参数（不存在的 ID）、颠倒参数顺序、超范围取值、疯狂重试……工具实现必须把<strong>模型的每次调用都当作不可信输入</strong>来防御（与《Harness 安全边界》同源）。</p>
                        <h2>五道工程防线</h2>
                        <ol>
                        <li><strong>输入校验</strong>：类型、范围、格式逐项校验；失败返回<code>{"error": "参数 start_date 格式应为 YYYY-MM-DD，收到 2024/1/1"}</code>——错误信息要<strong>教模型怎么改</strong>；</li>
                        <li><strong>超时熔断</strong>：任何外部调用（HTTP/DB）设置超时，超时返回"操作超时，可稍后重试"，绝不挂起整个 Agent；</li>
                        <li><strong>幂等与防重</strong>：写操作支持幂等键，避免模型重试导致重复下单/重复发信；</li>
                        <li><strong>限流与配额</strong>：昂贵工具（搜索、代码执行）加频次限制，返回"已达调用上限"；</li>
                        <li><strong>全程留痕</strong>：每次调用记录 参数/结果/耗时/是否成功——既是审计，也是下一课评测的数据源。</li>
                        </ol>
                        <h2>错误信息的"模型友好"写法</h2>
                        <pre><code># ❌ 差：模型无从下手
raise ValueError("invalid input")

# ✓ 好：说清哪里错、期望什么
return {"error": "order_id ORD-12345 不存在。可先用 search_orders 查询有效订单号"}</code></pre>
                        <blockquote>经验法则：工具错误的理想效果是模型看到错误后<strong>下一次就调对</strong>——错误信息是工具的自我教学材料。</blockquote>
                        """),
                new Lesson("外部系统工具实战：数据库、API、浏览器与代码执行", "AI 工具开发", 96, "高级", """
                    四大类高频工具的实现要点与安全边界：SQL 只读、REST 封装、浏览器自动化、代码解释器。""",
                    """
                        <h2>① 数据库工具：只读是底线</h2>
                        <ul>
                        <li>只授 SELECT 权限账号；执行前校验语句；默认 LIMIT；</li>
                        <li>把表结构 + 字段业务含义（"GMV=成交总额"）作为工具描述的一部分或独立 describe_schema 工具；</li>
                        <li>参考本站《实战：代码助手与 SQL 问答》。</li>
                        </ul>
                        <h2>② REST API 工具：包装而不是透传</h2>
                        <ul>
                        <li>不直接暴露"通用 HTTP 请求工具"（模型会乱传 URL），而是<strong>按业务封装</strong>成 create_ticket、get_user 等具体工具；</li>
                        <li>鉴权 Key 在工具内部管理，绝不作为模型可见参数；</li>
                        <li>返回值裁剪到任务所需字段。</li>
                        </ul>
                        <h2>③ 浏览器自动化工具</h2>
                        <ul>
                        <li>用 Playwright 封装 open_page / read_content / click 等原子工具；</li>
                        <li>网页内容是<strong>不可信输入</strong>：返回前剥离脚本与隐藏文本，防提示注入（见《MCP 安全》课）；</li>
                        <li>限定可访问域名白名单。</li>
                        </ul>
                        <h2>④ 代码执行工具（Code Interpreter）</h2>
                        <ul>
                        <li>最能放大能力的工具，也最危险——<strong>必须沙箱</strong>；</li>
                        <li>复用本站「Java 在线沙箱」的思路：独立目录、超时强杀、禁网络、限制内存；Python 生态用容器隔离更彻底；</li>
                        <li>返回 stdout + 运行状态，报错原样返回让模型修代码重试。</li>
                        </ul>
                        <h2>通用安全公式</h2>
                        <blockquote>每个工具上线前回答：它最坏能造成什么损失？然后把这个损失用权限、白名单、沙箱、审批圈到可接受范围。</blockquote>
                        """),
                new Lesson("工具评测与迭代：让工具越用越好", "AI 工具开发", 97, "高级", """
                    用数据驱动工具打磨：调用成功率、误选率、参数错误率三层指标，失败案例回填描述的迭代闭环。""",
                    """
                        <h2>工具也要有"考试"</h2>
                        <p>工具上线后，模型用它用得对不对是可测量的。三层指标：</p>
                        <ul>
                        <li><strong>误选率</strong>：该用 A 工具时选了 B —— 说明书（描述）写得让人误解；</li>
                        <li><strong>参数错误率</strong>：选对了但参数错 —— schema 或参数 description 不清；</li>
                        <li><strong>执行成功率</strong>：参数对但执行失败 —— 实现层问题（超时、依赖故障）。</li>
                        </ul>
                        <p>三层指标正好对应《AI 工具开发》前三课：误选率改描述、参数错误率改 schema、执行失败改实现。</p>
                        <h2>失败案例回填闭环</h2>
                        <pre><code>1. 记录每次调用：任务上下文 + 选了什么工具 + 传了什么参 + 结果
2. 每周复盘失败案例，归类到三层指标
3. 针对性修改：描述加一句边界说明 / 参数补枚举 / 实现加重试
4. 跑回归评测集（历史案例 + 新增失败案例），确认修复且未改坏其他
   ↺ 循环</code></pre>
                        <p>这套闭环与《提示词版本管理》《RAG 评估》一脉相承——<strong>LLM 应用的每一层都要评测驱动</strong>。</p>
                        <h2>描述 A/B：低成本高收益</h2>
                        <p>工具描述改一句话（如给 <code>search_web</code> 加上"仅在本地知识库查不到时使用"），误选率可能腰斩。改动小、见效快，是工具迭代的第一杠杆——但仍要过评测集验证，因为描述变化可能影响其他工具的被选概率。</p>
                        <h2>毕业清单</h2>
                        <ul>
                        <li>每个工具：单一职责、说明书自查通过、五道工程防线齐备；</li>
                        <li>每个工具集：三层指标有数、失败案例有回填记录；</li>
                        <li>能回答："这个工具最坏能造成什么损失，损失被什么机制圈住了？"</li>
                        </ul>
                        <blockquote>完成本模块后，你已具备把《Tool Calling》《MCP》《Harness》串联成<strong>生产级工具体系</strong>的完整能力。</blockquote>
                        """)
        );
    }
}
