package top.mengbaihe.langchainlearning.config;

import top.mengbaihe.langchainlearning.entity.Lesson;

import java.util.List;

/**
 * 第十一批知识库种子内容：7 篇 LangGraph 课程（orderIndex 78-84），从入门到精通。
 */
final class SeedLessonsLangGraph {

    private SeedLessonsLangGraph() {
    }

    static List<Lesson> all() {
        return List.of(
                new Lesson("LangGraph 是什么：把智能体画成一张图", "LangGraph", 78, "入门", """
                        LangGraph 入门第一课：为什么编排要"图化"，State/Node/Edge 三要素与第一个可运行的图。""",
                        """
                        <h2>为什么需要 LangGraph</h2>
                        <p>旧的 <code>AgentExecutor</code> 是黑盒循环：只能线性跑，难分支、难并行、难人工介入。<strong>LangGraph</strong> 把智能体建模为<strong>带状态的图</strong>：流程看得见、改得动、停得下 —— 生产级 Agent 的编排底座（LangChain 官方新项目都基于它）。</p>
                        <h2>三个核心概念（先背下来）</h2>
                        <ul>
                        <li><strong>State（状态）</strong>：一个共享的 TypedDict，节点间传递与累加更新；</li>
                        <li><strong>Node（节点）</strong>：普通函数，读状态、干活、返回状态更新；</li>
                        <li><strong>Edge（边）</strong>：节点间的转移规则，条件边实现分支与循环。</li>
                        </ul>
                        <h2>第一个可运行的图</h2>
                        <pre><code>pip install langgraph</code></pre>
                        <pre><code>from langgraph.graph import StateGraph, MessagesState, START, END

def chatbot(state: MessagesState):
    return {"messages": [llm.invoke(state["messages"])]}

graph = StateGraph(MessagesState)
graph.add_node("chatbot", chatbot)
graph.add_edge(START, "chatbot")
graph.add_edge("chatbot", END)

app = graph.compile()
result = app.invoke({"messages": [("user", "你好")]})
print(result["messages"][-1].content)</code></pre>
                        <h2>图化带来的四大能力</h2>
                        <ul>
                        <li><strong>可控分支与循环</strong>：条件边随意组合拓扑；</li>
                        <li><strong>持久化</strong>：任意步骤暂停/恢复（checkpoint）；</li>
                        <li><strong>可观察</strong>：每个节点的出入都可在 LangSmith 查看；</li>
                        <li><strong>流式</strong>：逐节点/逐 token 推送中间状态。</li>
                        </ul>
                        <p>本站《智能体编排》与《Harness》课程反复出现的"可控循环 + 状态 + 轨迹"，在 LangGraph 里就是这套原语。</p>
                        """),
                new Lesson("State 与 Reducer：图的状态机基础", "LangGraph", 79, "中级", """
                    状态如何流动与合并：TypedDict/Pydantic 定义 State，Annotated Reducer 定义"更新而非覆盖"。""",
                    """
                        <h2>State 是图的"血液"</h2>
                        <p>每个节点收到当前 State、返回<strong>对 State 的更新</strong>。默认语义是<strong>按字段覆盖</strong>——但你很快会遇到"消息列表要追加而不是替换"的需求，这就需要 Reducer。</p>
                        <h2>Reducer：定义"怎么合并"</h2>
                        <pre><code>from typing import Annotated
from langgraph.graph.message import add_messages

class State(TypedDict):
    messages: Annotated[list, add_messages]   # 追加合并
    query: str                                 # 直接覆盖
    retries: int                               # 直接覆盖</code></pre>
                        <p><code>add_messages</code> 是最常用的 Reducer：节点返回的新消息会<strong>追加</strong>到列表尾部，并自动处理 ID 去重。没有 Reducer 的字段，节点返回即覆盖。</p>
                        <h2>实战要点</h2>
                        <ul>
                        <li><strong>State 尽量小而准</strong>：只放流程需要的信息（消息、当前阶段、中间结果），大块资料外置存储只留引用；</li>
                        <li><strong>Pydantic 也支持</strong>：需要字段校验时用 BaseModel 定义 State；</li>
                        <li><strong>输入/输出分离</strong>：<code>StateGraph(schema, input=..., output=...)</code> 可以让图对外只暴露必要字段。</li>
                        </ul>
                        <h2>调试状态的正确姿势</h2>
                        <pre><code>app.invoke(initial_state)                # 拿最终状态
for ev in app.stream(initial_state):     # 逐节点观察状态演变
    print(ev)</code></pre>
                        <blockquote>状态设计是 LangGraph 开发的核心功力：State 画对了，节点就是一堆纯函数，好写好测。</blockquote>
                        """),
                new Lesson("节点与边：条件路由与子图", "LangGraph", 80, "中级", """
                    掌握图的骨架搭建：add_node/add_edge、条件边的路由函数、多起点并行与子图组合。""",
                    """
                        <h2>三种边</h2>
                        <ul>
                        <li><strong>普通边</strong>：<code>add_edge("A", "B")</code> —— A 完必到 B；</li>
                        <li><strong>条件边</strong>：<code>add_conditional_edges("A", router_fn, mapping)</code> —— 按 State 动态选路；</li>
                        <li><strong>START/END</strong>：入口与出口的特殊节点。</li>
                        </ul>
                        <pre><code>def route(state) -> str:
    last = state["messages"][-1].content
    if "报销" in last:
        return "finance"
    return "general"

graph.add_conditional_edges(
    "chatbot", route,
    {"finance": "finance_node", "general": "general_node"})</code></pre>
                        <h2>并行分支</h2>
                        <p>一个节点同时连向多个节点（如"同时检索三个知识库"），LangGraph 会<strong>并行执行</strong>它们，各自返回的状态更新按 Reducer 合并（如分别追加消息）—— 这就是 fan-out / fan-in 模式。</p>
                        <h2>子图（Subgraph）：图的复用</h2>
                        <p>编译好的图本身也是一个"大节点"，可以被父图 <code>add_node("sub", sub_graph)</code> 嵌入。多智能体系统的典型结构就是：<strong>每个智能体是一个子图，主管图负责调度</strong>。</p>
                        <h2>调试工具</h2>
                        <ul>
                        <li><code>app.get_graph().draw_mermaid()</code>：一键输出 Mermaid 图，可视化检查拓扑；</li>
                        <li><code>app.stream(..., stream_mode="updates")</code>：看每个节点的增量更新。</li>
                        </ul>
                        """),
                new Lesson("ReAct Agent 与工具节点：create_react_agent 深入", "LangGraph", 81, "高级", """
                    拆解预置的 create_react_agent：工具循环的图结构、消息流解剖，以及何时该自己画图替代它。""",
                    """
                        <h2>一行代码的 Agent，内部是一张图</h2>
                        <pre><code>from langgraph.prebuilt import create_react_agent

agent = create_react_agent(llm, tools=[search_tool, calc_tool])
agent.invoke({"messages": [("user", "北京现在几度？乘以 2 是多少？")]})</code></pre>
                        <p>它编译出的图只有两个节点：<strong>agent</strong>（调用模型）与 <strong>tools</strong>（执行工具），靠条件边循环：</p>
                        <pre><code>START → agent ─(有 tool_calls)→ tools → agent ─…
              └─(无 tool_calls)→ END</code></pre>
                        <p>这正是本站《Agent Loop》课那个循环的官方图实现 —— 模型点菜、ToolNode 上菜、结果作为 ToolMessage 回桌，直到模型不再点菜。</p>
                        <h2>常用定制</h2>
                        <ul>
                        <li><strong>自定义提示词</strong>：<code>prompt=...</code> 注入角色与规则；</li>
                        <li><strong>状态扩展</strong>：传自定义 State Schema 加字段（如 <code>remaining_steps</code> 防死循环）；</li>
                        <li><strong>结构化输出</strong>：<code>response_format=...</code> 让最终回答走结构化通道。</li>
                        </ul>
                        <h2>何时自己画图</h2>
                        <ul>
                        <li>流程有固定阶段（先检索再写再审）→ 自己定义节点与边，比裸 ReAct 可控；</li>
                        <li>需要多 Agent 协作、人工审批 → 必须自己建图（后续课程）；</li>
                        <li>原则依旧是：<strong>流程固定用图，真不确定才交给模型循环</strong>。</li>
                        </ul>
                        """),
                new Lesson("Checkpointer 与 Human-in-the-loop：持久化与人工介入", "LangGraph", 82, "高级", """
                    图的"存档点"与"暂停键"：Checkpointer 按 thread 持久化状态，interrupt 实现审批流与断点续跑。""",
                    """
                        <h2>Checkpointer：给图加"存档系统"</h2>
                        <pre><code>from langgraph.checkpoint.memory import MemorySaver

checkpointer = MemorySaver()          # 生产换 SqliteSaver/PostgresSaver
app = graph.compile(checkpointer=checkpointer)

config = {"configurable": {"thread_id": "user-42-thread-1"}}
app.invoke({"messages": [("user", "你好")]}, config)</code></pre>
                        <ul>
                        <li>每个<strong>thread_id</strong> 是一条独立会话，每步执行后的状态自动存档；</li>
                        <li>同一 thread 再次 invoke 自动带上历史 —— <strong>多轮记忆不用手动管理</strong>；</li>
                        <li>换 Sqlite/Postgres 存储后，重启服务会话也不丢。</li>
                        </ul>
                        <h2>Human-in-the-loop：危险操作前踩刹车</h2>
                        <pre><code>app = graph.compile(
    checkpointer=checkpointer,
    interrupt_before=["execute_trade"])   # 进该节点前暂停

# 第一次运行：跑到节点前停下
app.invoke(input, config)
# 人工审核后放行（None 表示沿用存档状态继续）
app.invoke(None, config)</code></pre>
                        <p>典型用途：执行下单/删除/发款等高危工具前暂停等审批；用户输入补充信息后继续；失败现场人工修复后续跑。<strong>这是黑盒 AgentExecutor 做不到的事</strong>。</p>
                        <h2>Time Travel：时光回溯</h2>
                        <p>因为每步都有存档，你可以取历史某个 checkpoint 的状态、修改后从那里重跑 —— 调试多智能体流程的利器（对应《Harness》课的可观察与恢复职责）。</p>
                        """),
                new Lesson("多智能体系统：Supervisor 与 Swarm 模式", "LangGraph", 83, "高级", """
                    从单 Agent 到团队：Supervisor 主管调度、Swarm 交接控制权两种多智能体拓扑的实现与取舍。""",
                    """
                        <h2>什么时候上多智能体</h2>
                        <p>单 Agent 工具超过十几个、提示词臃肿、上下文互相干扰时，<strong>按职责拆成多个专家 Agent</strong>（各自小工具集+专属提示词），效果和可维护性都会提升。代价是编排复杂度 —— 所以再次强调：先确定单 Agent 真的不够用。</p>
                        <h2>Supervisor 模式：中央调度</h2>
                        <pre><code>supervisor ──→ researcher ──┐
    ↑                       ├─→ 结果回传
    └────── writer ←────────┘
（主管用结构化输出决定 next 节点，循环直到 FINISH）</code></pre>
                        <ul>
                        <li>主管节点用 <code>with_structured_output</code> 输出 <code>{"next": "researcher" | "writer" | "FINISH"}</code>；</li>
                        <li>条件边按 <code>next</code> 路由；专家节点只管干活并回写 State；</li>
                        <li>官方封装：<code>langgraph-supervisor</code> 库几行代码搭好。</li>
                        </ul>
                        <h2>Swarm / Handoff 模式：去中心化交接</h2>
                        <ul>
                        <li>没有主管：每个 Agent 配一个<strong>交接工具（handoff）</strong>，干完自己的活直接把控制权连同相关状态转给同事；</li>
                        <li>适合"售前→售后→投诉"这类流程化接力；</li>
                        <li>官方封装：<code>langgraph-swarm</code>。</li>
                        </ul>
                        <h2>选型与共性</h2>
                        <ul>
                        <li>任务边界清晰、需要全局把控 → <strong>Supervisor</strong>；</li>
                        <li>流程像接力赛、Agent 间职责顺序明确 → <strong>Swarm</strong>；</li>
                        <li>共性基础：共享 State Schema、每 Agent 一个子图、Checkpointer 全程存档 —— 前几课的全部能力在这里汇合。</li>
                        </ul>
                        """),
                new Lesson("精通之路：生产化部署、流式与调试", "LangGraph", 84, "高级", """
                    走完最后一公里：多级流式输出、LangSmith 调试、LangGraph Platform 部署与生产检查清单。""",
                    """
                        <h2>流式：让图的执行过程"直播"</h2>
                        <pre><code># 逐节点状态更新
for ev in app.stream(inputs, config, stream_mode="updates"): ...
# 逐 token（LLM 层）
for chunk in app.stream(inputs, config, stream_mode="messages"): ...
# 双通道：values + messages 同时开
app.stream(inputs, config, stream_mode=["updates", "messages"])</code></pre>
                        <p>面向 C 端的 Agent 界面标准做法：节点执行过程实时展示（本站聊天页的步骤轨迹就是同款思路）+ 答案逐 token 输出。</p>
                        <h2>调试与可观察</h2>
                        <ul>
                        <li><strong>LangSmith</strong>：每个节点/边的输入输出、token、延迟全量 trace；</li>
                        <li><strong>Checkpointer 回溯</strong>：坏 case 取存档、改状态、局部重跑（time travel）；</li>
                        <li><strong>get_graph().draw_mermaid()</strong>：拓扑核对。</li>
                        </ul>
                        <h2>部署形态</h2>
                        <ul>
                        <li><strong>自托管</strong>：图编译产物就是普通 Python 对象，FastAPI 包一层即可（注意 Checkpointer 换持久化存储）；</li>
                        <li><strong>LangGraph Platform</strong>：官方托管运行时，内置持久化、Cron、流式与人机审批 API；</li>
                        <li><strong>队列化</strong>：长任务异步提交 + thread_id 轮询/推送结果。</li>
                        </ul>
                        <h2>生产检查清单</h2>
                        <ul>
                        <li>State 最小化；每个节点幂等、异常不吞；</li>
                        <li>危险工具前 <code>interrupt</code> 审批；工具调用全留痕；</li>
                        <li>步数/token 预算熔断（recursion_limit 与自定义计数）；</li>
                        <li>评测集回归（承接《评测 Harness》方法论）后再发版。</li>
                        </ul>
                        <blockquote>毕业路线：本模块 + 《Harness 架构》 + 《智能体编排》，你已经具备设计与运维生产级多智能体系统的完整知识栈。</blockquote>
                        """)
        );
    }
}
