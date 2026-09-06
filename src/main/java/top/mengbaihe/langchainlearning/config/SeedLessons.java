package top.mengbaihe.langchainlearning.config;

import top.mengbaihe.langchainlearning.entity.Lesson;

import java.util.List;

/**
 * 18 篇 LangChain 中文教程的种子内容。
 */
final class SeedLessons {

    private SeedLessons() {
    }

    static List<Lesson> all() {
        List<Lesson> base = List.of(
                new Lesson("LangChain 是什么？", "入门基础", 1, "入门", """
                        LangChain 是目前最流行的 LLM 应用开发框架，本课介绍它解决什么问题、能做什么，以及它的整体心智模型。""",
                        """
                        <h2>一句话理解 LangChain</h2>
                        <p>LangChain 是一个用于开发<strong>大语言模型（LLM）驱动应用</strong>的开源框架。它把"调用模型"这件简单的事，扩展成了一套完整的工程体系：提示词管理、上下文记忆、工具调用、检索增强（RAG）、多智能体协作等。</p>
                        <h2>它解决什么问题</h2>
                        <p>直接调用 LLM API 只能获得一次问答。但真实应用往往需要：</p>
                        <ul>
                        <li>把模型输出<strong>结构化</strong>（JSON、表格、代码）；</li>
                        <li>让模型<strong>记住历史对话</strong>；</li>
                        <li>让模型访问<strong>外部数据</strong>（文档、数据库、网页）；</li>
                        <li>让模型<strong>执行动作</strong>（搜索、调接口、写文件）。</li>
                        </ul>
                        <p>LangChain 为以上每一项都提供了标准化组件，你只需要像搭积木一样组合它们。</p>
                        <h2>典型应用场景</h2>
                        <ul>
                        <li><strong>问答机器人 / 客服助手</strong>：结合企业知识库的 RAG 问答；</li>
                        <li><strong>文档分析</strong>：总结、抽取、对比长文档；</li>
                        <li><strong>Agent 自动化</strong>：让模型自主规划并调用工具完成任务；</li>
                        <li><strong>结构化数据提取</strong>：从非结构化文本中抽取字段。</li>
                        </ul>
                        <blockquote>记忆口诀：LangChain = 模型（LLM）+ 记忆（Memory）+ 知识（RAG）+ 行动（Tools/Agent）。</blockquote>
                        <h2>Python 版还是 JS 版？</h2>
                        <p>LangChain 有 <code>langchain</code>（Python）与 <code>langchainjs</code>（TypeScript/JS）两个主要实现，概念完全一致。本站教程默认使用 Python 示例。</p>
                        """),
                new Lesson("环境搭建与第一个程序", "入门基础", 2, "入门", """
                        手把手安装 Python 环境与 LangChain，配置模型 API Key，跑通第一个对话程序。""",
                        """
                        <h2>安装</h2>
                        <p>推荐使用 Python 3.10+，并创建虚拟环境：</p>
                        <pre><code>python -m venv .venv
source .venv/bin/activate   # Windows: .venv\\Scripts\\activate
pip install -U langchain langchain-openai</code></pre>
                        <h2>配置模型</h2>
                        <p>LangChain 通过"集成包"连接各家模型。以 OpenAI 兼容接口为例：</p>
                        <pre><code>import os
os.environ["OPENAI_API_KEY"] = "sk-..."   # 或启动前在终端导出

from langchain_openai import ChatOpenAI

llm = ChatOpenAI(model="gpt-4o-mini", temperature=0.7)
resp = llm.invoke("用一句话介绍 LangChain")
print(resp.content)</code></pre>
                        <p>如果使用国产模型（如智谱 GLM、通义、DeepSeek），大多提供 OpenAI 兼容接口，只需修改 <code>base_url</code>：</p>
                        <pre><code>llm = ChatOpenAI(
    model="glm-4-flash",
    base_url="https://open.bigmodel.cn/api/paas/v4",
    api_key="你的智谱Key",
)</code></pre>
                        <h2>验证安装</h2>
                        <pre><code>import langchain
print(langchain.__version__)</code></pre>
                        <blockquote>小贴士：API Key 永远不要写死在代码里提交到仓库，使用环境变量或 <code>.env</code> 文件（配合 <code>python-dotenv</code>）。</blockquote>
                        """),
                new Lesson("核心架构总览：LangChain 的模块地图", "入门基础", 3, "入门", """
                        横向浏览 LangChain 的全部核心模块：Model I/O、Retrieval、Chains、Agents、Memory，建立全局认知。""",
                        """
                        <h2>模块地图</h2>
                        <p>LangChain 生态可以概括为六大模块：</p>
                        <ul>
                        <li><strong>Model I/O</strong>：与模型交互 —— 提示词模板（Prompts）、模型调用（LLM/ChatModel）、输出解析（Output Parsers）；</li>
                        <li><strong>Retrieval</strong>：外部知识接入 —— 文档加载、切分、向量化（Embedding）、向量库检索；</li>
                        <li><strong>Chains / LCEL</strong>：把组件串联成工作流（<code>prompt | llm | parser</code>）；</li>
                        <li><strong>Agents</strong>：让模型自主决策调用什么工具；</li>
                        <li><strong>Memory</strong>：为链和 Agent 提供对话状态；</li>
                        <li><strong>Callbacks</strong>：日志、追踪与可观测性（配合 LangSmith）。</li>
                        </ul>
                        <h2>分层包结构</h2>
                        <p>2023 年后 LangChain 拆分为多个包，职责更清晰：</p>
                        <ul>
                        <li><code>langchain-core</code>：基础抽象与 LCEL 运行时；</li>
                        <li><code>langchain-community</code>：社区集成（各文档加载器、向量库等）；</li>
                        <li><code>langchain-openai</code> 等伙伴包：具体模型集成；</li>
                        <li><code>langgraph</code>：新一代 Agent 编排框架（替代旧 AgentExecutor）。</li>
                        </ul>
                        <h2>一次调用的完整链路</h2>
                        <pre><code>用户输入 → Prompt 模板渲染 → （可选：检索相关资料）
        → ChatModel 调用 → Output Parser → 最终结果</code></pre>
                        <p>后续课程将逐个展开这些模块，先记住这张地图即可。</p>
                        """),
                new Lesson("Model I/O：与模型交互的三要素", "入门基础", 4, "入门", """
                        理解 Prompt、LLM 与 Output Parser 三件套，掌握 ChatModel 的系统消息与角色概念。""",
                        """
                        <h2>三要素</h2>
                        <p>Model I/O 模块描述了"模型交互"的完整流程：</p>
                        <ol>
                        <li><strong>Prompt（提示词）</strong>：你喂给模型什么；</li>
                        <li><strong>Model（模型）</strong>：用哪种模型、什么参数去推理；</li>
                        <li><strong>Output Parser（输出解析）</strong>：如何把文本回复变成程序可用的数据。</li>
                        </ol>
                        <h2>消息与角色</h2>
                        <p>对话模型的消息有角色之分：</p>
                        <pre><code>from langchain_core.messages import SystemMessage, HumanMessage, AIMessage

messages = [
    SystemMessage(content="你是一位资深 Python 导师"),
    HumanMessage(content="什么是装饰器？"),
]
resp = llm.invoke(messages)
print(resp.content)</code></pre>
                        <ul>
                        <li><strong>System</strong>：设定模型的人设与规则，权重最高；</li>
                        <li><strong>Human</strong>：用户输入；</li>
                        <li><strong>AI</strong>：模型的历史回复（多轮对话时传入）。</li>
                        </ul>
                        <h2>关键模型参数</h2>
                        <ul>
                        <li><code>temperature</code>：随机性。0 = 稳定可复现（适合抽取/分类），0.7+ = 更有创造性（适合写作）；</li>
                        <li><code>max_tokens</code>：回复长度上限；</li>
                        <li><code>stop</code>：遇到指定字符串即停止生成。</li>
                        </ul>
                        <blockquote>实践建议：分类、信息抽取等任务把 temperature 设为 0；创意写作用 0.7~1.0。</blockquote>
                        """),
                new Lesson("Prompt Templates：提示词模板", "核心概念", 5, "入门", """
                        学习用 ChatPromptTemplate 管理提示词，使用变量插值与 MessagesPlaceholder 复用模板。""",
                        """
                        <h2>为什么需要模板</h2>
                        <p>把提示词硬编码在字符串里难以复用与测试。<code>ChatPromptTemplate</code> 让提示词成为带参数的"函数"：</p>
                        <pre><code>from langchain_core.prompts import ChatPromptTemplate

prompt = ChatPromptTemplate.from_messages([
    ("system", "你是一位{domain}领域的翻译专家，把用户输入翻译成英文。"),
    ("human", "{text}"),
])

rendered = prompt.invoke({"domain": "计算机", "text": "检索增强生成"})
print(rendered.to_messages())</code></pre>
                        <h2>MessagesPlaceholder：动态插入历史</h2>
                        <p>多轮对话时，需要在模板中预留"历史消息槽位"：</p>
                        <pre><code>from langchain_core.prompts import ChatPromptTemplate, MessagesPlaceholder

prompt = ChatPromptTemplate.from_messages([
    ("system", "你是一个耐心的助手。"),
    MessagesPlaceholder("history"),          # 对话历史插入点
    ("human", "{question}"),
])</code></pre>
                        <h2>写好提示词的原则</h2>
                        <ul>
                        <li><strong>明确角色</strong>：告诉模型它是谁、服务谁；</li>
                        <li><strong>给出格式</strong>：要求 JSON / 列表 / 表格等具体输出形态；</li>
                        <li><strong>提供示例</strong>：一两个 few-shot 例子胜过长篇描述；</li>
                        <li><strong>划定边界</strong>：明确"不知道就说不知道"，减少幻觉。</li>
                        </ul>
                        """),
                new Lesson("Few-shot 示例与提示工程技巧", "核心概念", 6, "中级", """
                        通过少量示例引导模型行为，掌握 few-shot 模板与常见提示工程模式。""",
                        """
                        <h2>Few-shot Prompting</h2>
                        <p>在提示词中直接给模型几组"输入→输出"示例，是最简单有效的对齐手段：</p>
                        <pre><code>from langchain_core.prompts import FewShotChatMessagePromptTemplate

examples = [
    {"input": "开心", "output": "情绪：正面"},
    {"input": "服务器崩了，真烦", "output": "情绪：负面"},
    {"input": "今天周三", "output": "情绪：中性"},
]
example_prompt = ChatPromptTemplate.from_messages([
    ("human", "{input}"), ("ai", "{output}"),
])
few_shot = FewShotChatMessagePromptTemplate(
    example_prompt=example_prompt, examples=examples)

prompt = ChatPromptTemplate.from_messages([
    ("system", "判断用户输入的情绪倾向。"),
    few_shot,
    ("human", "{input}"),
])</code></pre>
                        <h2>常用提示工程模式</h2>
                        <ul>
                        <li><strong>思维链（CoT）</strong>：加一句"请一步步思考"，推理类任务正确率明显提升；</li>
                        <li><strong>结构化要求</strong>：给出输出 JSON 的字段模板，让模型照着填；</li>
                        <li><strong>自我检查</strong>：要求模型先列出依据再下结论；</li>
                        <li><strong>否定约束放最后</strong>：模型对提示词末尾内容更敏感。</li>
                        </ul>
                        <h2>示例选择策略</h2>
                        <p>当示例库很大时，可按语义相似度动态挑选与当前输入最接近的 k 条示例（<code>SemanticSimilarityExampleSelector</code>），兼顾效果与 token 成本。</p>
                        """),
                new Lesson("Output Parsers：结构化输出", "核心概念", 7, "中级", """
                        把模型的自由文本变成 JSON、Pydantic 对象等结构化数据，掌握 JsonOutputParser 与 with_structured_output。""",
                        """
                        <h2>为什么需要解析器</h2>
                        <p>应用代码无法直接消费一段自然语言。Output Parser 负责"文本 → 结构"：</p>
                        <pre><code>from langchain_core.output_parsers import StrOutputParser, JsonOutputParser
from pydantic import BaseModel, Field

class Book(BaseModel):
    title: str = Field(description="书名")
    author: str = Field(description="作者")
    year: int = Field(description="出版年份")

parser = JsonOutputParser(pydantic_object=Book)

prompt = ChatPromptTemplate.from_messages([
    ("system", "提取图书信息，输出 JSON。{format_instructions}"),
    ("human", "{text}"),
]).partial(format_instructions=parser.get_format_instructions())

chain = prompt | llm | parser
result = chain.invoke({"text": "《三体》是刘慈欣 2008 年出版的科幻小说"})
print(result)   # {'title': '三体', 'author': '刘慈欣', 'year': 2008}</code></pre>
                        <h2>推荐做法：with_structured_output</h2>
                        <p>现代模型支持"工具调用式"的结构化输出，比纯提示词更可靠：</p>
                        <pre><code>structured_llm = llm.with_structured_output(Book)
book: Book = structured_llm.invoke("介绍一下《三体》")
print(book.title, book.author)</code></pre>
                        <h2>解析失败怎么办</h2>
                        <ul>
                        <li>使用 <code>OutputFixingParser</code>：解析失败时把错误喂回模型自动修复；</li>
                        <li>提示词中明确"只输出 JSON，不要附加任何解释"；</li>
                        <li>temperature 设为 0。</li>
                        </ul>
                        """),
                new Lesson("Chains 与 LCEL：链式组合的艺术", "核心概念", 8, "中级", """
                        掌握 LangChain Expression Language（LCEL），用管道符把组件组装成可流式、可并行的链。""",
                        """
                        <h2>LCEL 是什么</h2>
                        <p>LCEL（LangChain Expression Language）是 LangChain 的组合语法：用 <code>|</code> 把组件像管道一样串起来。最经典的形态：</p>
                        <pre><code>chain = prompt | llm | parser
result = chain.invoke({"topic": "量子计算"})</code></pre>
                        <p>等价于依次执行：渲染提示词 → 调用模型 → 解析输出。</p>
                        <h2>为什么用 LCEL 而不是手写函数</h2>
                        <p>所有 LCEL 组件都实现自 <code>Runnable</code> 协议，天然获得这些能力：</p>
                        <ul>
                        <li><strong>stream</strong>：流式输出（逐 token 返回）；</li>
                        <li><strong>batch</strong>：并发批量调用；</li>
                        <li><strong>ainvoke</strong>：异步执行；</li>
                        <li><strong>fallbacks</strong>：主模型失败自动切换备用模型。</li>
                        </ul>
                        <h2>常用组合子</h2>
                        <pre><code>from langchain_core.runnables import RunnableParallel, RunnablePassthrough

# 并行分支：同一输入同时走两条链
parallel = RunnableParallel(joke=joke_chain, poem=poem_chain)

# 透传：把输入原样传给下一步（RAG 中常用）
chain = RunnablePassthrough.assign(context=retriever) | prompt | llm</code></pre>
                        <h2>一个完整例子</h2>
                        <pre><code>from langchain_core.output_parsers import StrOutputParser

prompt = ChatPromptTemplate.from_template("给关于{topic}的一句话说一个冷笑话")
chain = prompt | llm | StrOutputParser()

for chunk in chain.stream({"topic": "程序员"}):
    print(chunk, end="", flush=True)</code></pre>
                        """),
                new Lesson("Memory：让对话拥有记忆", "核心概念", 9, "中级", """
                        理解对话状态管理：从手动维护消息列表到 ConversationTokenBufferMemory 等策略。""",
                        """
                        <h2>模型本身没有记忆</h2>
                        <p>LLM 是无状态的：所谓"记忆"，就是把<strong>历史消息</strong>再次发给模型。Memory 模块管理的正是"历史消息如何收集、如何裁剪"。</p>
                        <h2>最朴素的方式：手动维护列表</h2>
                        <pre><code>history = []
while True:
    q = input("> ")
    history.append(HumanMessage(content=q))
    resp = llm.invoke(history)
    history.append(resp)
    print(resp.content)</code></pre>
                        <h2>LangChain 的 Memory 策略</h2>
                        <ul>
                        <li><strong>ChatMessageHistory</strong>：最基础的消息存储（内存 / Redis / SQLite 等后端）；</li>
                        <li><strong>ConversationBufferMemory</strong>：原样保留全部历史 —— 简单但 token 增长快；</li>
                        <li><strong>ConversationBufferWindowMemory</strong>：只保留最近 k 轮 —— 成本可控，丢失远期信息；</li>
                        <li><strong>ConversationTokenBufferMemory</strong>：按 token 上限裁剪；</li>
                        <li><strong>ConversationSummaryMemory</strong>：用模型把历史压缩成摘要 —— 长对话首选。</li>
                        </ul>
                        <h2>在 LCEL 中接入记忆</h2>
                        <pre><code>from langchain_core.runnables.history import RunnableWithMessageHistory
from langchain_community.chat_message_histories import SQLChatMessageHistory

def get_history(session_id):
    return SQLChatMessageHistory(session_id, "sqlite:///chat.db")

chain = prompt | llm
chain_with_history = RunnableWithMessageHistory(
    chain, get_history,
    input_messages_key="question",
    history_messages_key="history",
)
# 调用时通过 config 指定会话
chain_with_history.invoke({"question": "我叫小明"},
                          config={"configurable": {"session_id": "user-1"}})</code></pre>
                        """),
                new Lesson("Callbacks 与调试：追踪执行过程", "核心概念", 10, "中级", """
                        用 Callback 与 Verbose 模式观察链的每一步输入输出，为接入 LangSmith 打基础。""",
                        """
                        <h2>为什么需要可观测性</h2>
                        <p>链一长，"中间到底发生了什么"就难以肉眼判断：提示词渲染成了什么样？模型实际收到了什么？检索到了哪些文档？</p>
                        <h2>最快的方式：verbose</h2>
                        <pre><code>import langchain
langchain.debug = True   # 等价于全局 verbose
result = chain.invoke({"topic": "RAG"})
langchain.debug = False</code></pre>
                        <h2>Callback Handler</h2>
                        <p>LangChain 在链执行的每个节点（模型调用前后、工具执行前后）都会触发回调事件，你可以订阅它们：</p>
                        <pre><code>from langchain_core.callbacks import BaseCallbackHandler

class MyHandler(BaseCallbackHandler):
    def on_llm_start(self, serialized, prompts, **kwargs):
        print("[LLM 开始] ", prompts)

    def on_llm_end(self, response, **kwargs):
        print("[LLM 结束] ", response.generations[0][0].text)

chain.invoke({"topic": "Agent"}, config={"callbacks": [MyHandler()]})</code></pre>
                        <h2>进阶：LangSmith</h2>
                        <p>回调机制的"官方放大版"是 <strong>LangSmith</strong> 平台：可视化 trace、按会话查看每一步的输入输出与耗时、构建评测数据集。本站生态篇有专门课程。</p>
                        """),
                new Lesson("Agents：智能体工作原理", "进阶应用", 11, "中级", """
                        理解 Agent 的 ReAct 循环：思考 → 行动 → 观察，以及 create_react_agent 的使用。""",
                        """
                        <h2>Chain 与 Agent 的区别</h2>
                        <p>Chain 的执行路径是<strong>写死</strong>的：A → B → C。Agent 则由模型<strong>自主决定</strong>下一步做什么：它可以多次调用工具、观察结果、修正方向，直到完成任务。</p>
                        <h2>ReAct 循环</h2>
                        <p>最经典的 Agent 范式是 ReAct（Reason + Act）：</p>
                        <pre><code>Thought: 我需要先知道今天的天气 →
Action: 查询天气(北京) →
Observation: 晴，28℃ →
Thought: 信息足够了 →
Final Answer: 北京今天晴，28℃，适合出行。</code></pre>
                        <p>模型输出"思考 + 行动"，框架执行行动并把"观察"结果喂回，循环直到给出最终答案。</p>
                        <h2>一个最小 Agent 示例（LangGraph 版）</h2>
                        <pre><code>pip install langgraph</code></pre>
                        <pre><code>from langgraph.prebuilt import create_react_agent

def calculator(expr: str) -> str:
    \"\"\"计算数学表达式\"\"\"
    return str(eval(expr))

agent = create_react_agent(llm, tools=[calculator])
result = agent.invoke(
    {"messages": [("user", "128 乘以 456 再加 17 是多少？")]}
)
print(result["messages"][-1].content)</code></pre>
                        <h2>何时用 Agent，何时用 Chain</h2>
                        <ul>
                        <li>步骤固定、可枚举 → 用 <strong>Chain</strong>（更稳定、更便宜、更快）；</li>
                        <li>步骤不可预知、需要动态决策 → 用 <strong>Agent</strong>。</li>
                        </ul>
                        <blockquote>原则：能用 Chain 解决就不要上 Agent。</blockquote>
                        """),
                new Lesson("Tool Calling：让模型调用工具", "进阶应用", 12, "中级", """
                        学习 @tool 装饰器定义工具，理解 bind_tools 与 ToolMessage 的交互协议。""",
                        """
                        <h2>什么是工具</h2>
                        <p>工具（Tool）是暴露给模型的"函数"：模型看到工具的<strong>名称、描述、参数 schema</strong>，在需要时输出"我想调用某工具及参数"，由应用侧真正执行并把结果返回给模型。</p>
                        <blockquote>注意：模型并不执行代码，它只是"点菜"，执行永远发生在你的应用里。</blockquote>
                        <h2>定义工具</h2>
                        <pre><code>from langchain_core.tools import tool

@tool
def search_weather(city: str) -> str:
    \"\"\"查询指定城市今天的天气。city 为中文城市名。\"\"\"
    # 实际项目中这里调用真实 API
    return f"{city}：晴，28℃"

print(search_weather.name, search_weather.description)
print(search_weather.args_schema.model_json_schema())</code></pre>
                        <p><strong>docstring 很重要</strong> —— 它就是模型判断"何时该用这个工具"的依据。</p>
                        <h2>手动完成一次工具调用循环</h2>
                        <pre><code>llm_with_tools = llm.bind_tools([search_weather])

resp = llm_with_tools.invoke("北京天气怎么样？")
tool_call = resp.tool_calls[0]
print(tool_call["name"], tool_call["args"])

tool_result = search_weather.invoke(tool_call["args"])

# 把工具结果作为 ToolMessage 回传
from langchain_core.messages import ToolMessage
final = llm_with_tools.invoke([
    ("user", "北京天气怎么样？"),
    resp,
    ToolMessage(content=tool_result, tool_call_id=tool_call["id"]),
])
print(final.content)</code></pre>
                        <h2>工具设计要点</h2>
                        <ul>
                        <li>名称与描述用模型易理解的语言，写清参数含义；</li>
                        <li>单个工具职责单一，避免"万能工具"；</li>
                        <li>参数用简单类型，带默认值；</li>
                        <li>工具内部做好异常捕获，把错误信息（而非抛异常）返回给模型。</li>
                        </ul>
                        """),
                new Lesson("RAG 检索增强生成：原理", "进阶应用", 13, "高级", """
                        理解 RAG 的核心思想：把知识放进提示词。掌握 Embedding 与语义检索的原理。""",
                        """
                        <h2>为什么需要 RAG</h2>
                        <p>模型的知识止于训练数据，且不了解你的私有资料。<strong>RAG（Retrieval-Augmented Generation）</strong>的思路很朴素：回答前先<strong>检索</strong>出相关资料，把资料塞进提示词，让模型"开卷考试"。</p>
                        <h2>Embedding：把文字变成向量</h2>
                        <p>Embedding 模型把任意文本映射为高维向量，<strong>语义相近的文本向量距离也相近</strong>。"如何退货" 和 "退款流程是什么" 逐字不同，但向量会非常接近 —— 这就是语义检索的基础。</p>
                        <h2>RAG 的两个阶段</h2>
                        <p><strong>离线索引：</strong></p>
                        <pre><code>文档 → 切分(Chunking) → Embedding → 存入向量库</code></pre>
                        <p><strong>在线问答：</strong></p>
                        <pre><code>用户问题 → Embedding → 向量库检索 Top-K 相关片段
        → 拼进 Prompt → LLM 生成答案</code></pre>
                        <h2>Chunking 切分策略</h2>
                        <ul>
                        <li>块大小常见 300~1000 字符，带 10%~20% 重叠；</li>
                        <li>按语义边界切（标题、段落），优于按固定长度硬切；</li>
                        <li>块太大 → 噪音多且费 token；块太小 → 上下文不完整。</li>
                        </ul>
                        <h2>RAG 的价值</h2>
                        <ul>
                        <li>知识可随时更新，无需重新训练模型；</li>
                        <li>答案可附带来源引用，可追溯、可验证；</li>
                        <li>大幅减少幻觉 —— 模型只依据检索到的内容作答。</li>
                        </ul>
                        """),
                new Lesson("RAG 实战：文档加载、切分与向量化", "进阶应用", 14, "高级", """
                        用 DocumentLoaders、RecursiveCharacterTextSplitter 与向量库，端到端跑通一个 RAG 问答链。""",
                        """
                        <h2>第一步：加载文档</h2>
                        <pre><code>from langchain_community.document_loaders import (
    TextLoader, PyPDFLoader, WebBaseLoader
)

docs = TextLoader("knowledge.txt", encoding="utf-8").load()
# docs: List[Document]，每个 Document 有 page_content 与 metadata</code></pre>
                        <h2>第二步：切分</h2>
                        <pre><code>from langchain_text_splitters import RecursiveCharacterTextSplitter

splitter = RecursiveCharacterTextSplitter(
    chunk_size=500,
    chunk_overlap=80,
    separators=["\\n\\n", "\\n", "。", "，", ""],  # 中文友好
)
chunks = splitter.split_documents(docs)
print(len(chunks))</code></pre>
                        <h2>第三步：向量化并入库</h2>
                        <pre><code>from langchain_openai import OpenAIEmbeddings
from langchain_community.vectorstores import FAISS

embeddings = OpenAIEmbeddings(model="text-embedding-3-small")
vectorstore = FAISS.from_documents(chunks, embeddings)
retriever = vectorstore.as_retriever(search_kwargs={"k": 3})</code></pre>
                        <h2>第四步：组装 RAG 链</h2>
                        <pre><code>from langchain_core.prompts import ChatPromptTemplate
from langchain_core.output_parsers import StrOutputParser
from langchain_core.runnables import RunnablePassthrough

prompt = ChatPromptTemplate.from_messages([
    ("system", "仅根据以下资料回答问题，资料中没有就说不知道：\\n\\n{context}"),
    ("human", "{question}"),
])

def format_docs(docs):
    return "\\n\\n".join(d.page_content for d in docs)

rag_chain = (
    {"context": retriever | format_docs, "question": RunnablePassthrough()}
    | prompt | llm | StrOutputParser()
)
print(rag_chain.invoke("退货流程是怎样的？"))</code></pre>
                        <blockquote>这份骨架适用于几乎所有 RAG 项目，值得逐行吃透。</blockquote>
                        """),
                new Lesson("Vector Stores：向量数据库选型与使用", "进阶应用", 15, "高级", """
                        对比主流向量数据库（FAISS、Chroma、Milvus、PGVector），掌握相似度检索与元数据过滤。""",
                        """
                        <h2>选型速查</h2>
                        <ul>
                        <li><strong>FAISS</strong>：Facebook 开源库，纯内存、极快，适合原型与中小数据；</li>
                        <li><strong>Chroma</strong>：开箱即用的嵌入式向量库，API 友好，适合本地开发；</li>
                        <li><strong>Milvus / Qdrant / Weaviate</strong>：独立服务的分布式向量库，生产级大数据量；</li>
                        <li><strong>PGVector</strong>：给 PostgreSQL 加向量能力，一个库搞定"业务数据 + 向量"；</li>
                        <li><strong>Elasticsearch / Redis</strong>：已有基础设施时顺带支持向量检索。</li>
                        </ul>
                        <h2>基本操作（以 Chroma 为例）</h2>
                        <pre><code>from langchain_chroma import Chroma

vectorstore = Chroma.from_documents(chunks, embedding=embeddings,
                                    persist_directory="./chroma_db")

# 相似度检索
hits = vectorstore.similarity_search("退款政策", k=3)

# 带分数检索（分数越小越相似）
hits = vectorstore.similarity_search_with_score("退款政策", k=3)

# 元数据过滤
hits = vectorstore.similarity_search(
    "退款政策", k=3, filter={"source": "policy.pdf"})</code></pre>
                        <h2>检索器进阶</h2>
                        <ul>
                        <li><strong>MMR（最大边际相关）</strong>：兼顾相关性与多样性，避免返回 k 条几乎相同的片段；</li>
                        <li><strong>混合检索</strong>：向量检索 + BM25 关键词检索取长补短，用 RRF 融合排序；</li>
                        <li><strong>Parent-Document 检索</strong>：用小块检索、返回其所属大块，兼顾精度与上下文。</li>
                        </ul>
                        """),
                new Lesson("LangSmith：可观测性与评估", "生态与工具", 16, "中级", """
                        用 LangSmith 做 trace 调试、数据集评测与线上监控，建立 LLM 应用的质量保障闭环。""",
                        """
                        <h2>LangSmith 是什么</h2>
                        <p>LangSmith 是 LangChain 官方的 <strong>LLM DevOps 平台</strong>，解决三个问题：看得见（trace）、测得准（evaluation）、管得住（monitoring）。</p>
                        <h2>接入只需两个环境变量</h2>
                        <pre><code>export LANGSMITH_TRACING=true
export LANGSMITH_API_KEY="你的Key"
# 之后所有 LangChain 调用自动上报 trace</code></pre>
                        <p>打开控制台即可看到每次调用的完整链路：提示词渲染结果、模型原始输入输出、工具调用参数、每步耗时与 token 消耗。</p>
                        <h2>数据集评测</h2>
                        <pre><code>from langsmith import Client

client = Client()
dataset = client.create_dataset("rag-qa-评测集")
client.create_examples(
    dataset_id=dataset.id,
    inputs=[{"question": "退货流程是什么？"},
            {"question": "会员积分怎么用？"}],
    outputs=[{"answer": "……"}, {"answer": "……"}],  # 标准答案
)</code></pre>
                        <p>再配置评估器（如正确性、相关性、幻觉检查），即可批量跑分并对比不同提示词/模型版本的效果。</p>
                        <h2>实践中最有价值的三件事</h2>
                        <ul>
                        <li>上线前：用评测集回归验证每次提示词改动；</li>
                        <li>上线后：按 trace 排查坏 case，回填进评测集；</li>
                        <li>长期：监控延迟、token 成本与失败率曲线。</li>
                        </ul>
                        """),
                new Lesson("LangGraph：有状态多智能体编排", "生态与工具", 17, "高级", """
                        认识 LangChain 生态的下一代编排框架 LangGraph：图结构、状态机与循环控制。""",
                        """
                        <h2>为什么出现 LangGraph</h2>
                        <p>旧的 <code>AgentExecutor</code> 是"黑盒循环"：只能线性执行，难以分支、并行、人工介入。生产级 Agent 需要更精细的控制流 —— 于是有了 <strong>LangGraph</strong>：把工作流建模为<strong>带状态的图（Graph）</strong>。</p>
                        <h2>三个核心概念</h2>
                        <ul>
                        <li><strong>State（状态）</strong>：一个共享的 TypedDict，节点间传递与累加更新；</li>
                        <li><strong>Node（节点）</strong>：普通函数，接收状态、返回状态更新（往往是"调用一次 LLM 或工具"）；</li>
                        <li><strong>Edge（边）</strong>：节点的转移关系，支持条件边实现分支与循环。</li>
                        </ul>
                        <h2>最小示例</h2>
                        <pre><code>from langgraph.graph import StateGraph, MessagesState, START, END

def chatbot(state: MessagesState):
    return {"messages": [llm.invoke(state["messages"])]}

graph = StateGraph(MessagesState)
graph.add_node("chatbot", chatbot)
graph.add_edge(START, "chatbot")
graph.add_edge("chatbot", END)

app = graph.compile()
result = app.invoke({"messages": [("user", "你好")]})</code></pre>
                        <p>加上带条件边的工具节点，就是自定义版 ReAct Agent；再加 human-in-the-loop 检查点，即可实现"人工审批后继续执行"。</p>
                        <h2>LangGraph 的杀手锏</h2>
                        <ul>
                        <li><strong>持久化 checkpoint</strong>：任意步骤可暂停/恢复，天然支持人工介入；</li>
                        <li><strong>循环与分支</strong>：多智能体协作、自我修正（reflect）等复杂拓扑；</li>
                        <li><strong>time-travel</strong>：回到历史某节点换条路重新执行。</li>
                        </ul>
                        <blockquote>新项目做 Agent，直接从 LangGraph 开始。</blockquote>
                        """),
                new Lesson("LangServe 与部署：把链变成服务", "生态与工具", 18, "中级", """
                        用 LangServe 把 LCEL 链一键暴露为 REST API（含流式），了解生产部署要点。""",
                        """
                        <h2>LangServe 一键成 API</h2>
                        <p>LangServe 基于 FastAPI，把任何 Runnable 自动包装成带 REST + Playground 的服务：</p>
                        <pre><code>pip install "langserve[all]"</code></pre>
                        <pre><code>from fastapi import FastAPI
from langserve import add_routes

app = FastAPI(title="我的 RAG 服务")
add_routes(app, rag_chain, path="/rag")

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)</code></pre>
                        <p>启动后自动获得：</p>
                        <ul>
                        <li><code>POST /rag/invoke</code>：同步调用；</li>
                        <li><code>POST /rag/stream</code>：流式输出（SSE）；</li>
                        <li><code>POST /rag/batch</code>：并发批量；</li>
                        <li><code>/rag/playground</code>：可视化调试界面。</li>
                        </ul>
                        <h2>生产部署检查清单</h2>
                        <ul>
                        <li><strong>密钥管理</strong>：API Key 走环境变量或密钥管理服务，绝不入库；</li>
                        <li><strong>超时与重试</strong>：LLM 调用设置超时，用 <code>.with_fallbacks()</code> 做降级；</li>
                        <li><strong>限流与配额</strong>：防止恶意刷量导致 token 账单爆炸；</li>
                        <li><strong>输入校验</strong>：Pydantic 约束入参，防注入式提示词攻击；</li>
                        <li><strong>可观测性</strong>：接入 LangSmith，保留完整 trace 便于排查；</li>
                        <li><strong>流式</strong>：面向 C 端务必用 stream，首字延迟从数秒降到毫秒级。</li>
                        </ul>
                        <h2>下一步去哪</h2>
                        <p>恭喜完成全部课程！建议立刻做一个自己的小项目（例如：个人知识库问答机器人），用到的正是本站全部核心知识点。</p>
                        """)
        );
        return new java.util.ArrayList<>() {{
            addAll(base);
            addAll(SeedLessonsExtra.all());
            addAll(SeedLessonsML.all());
            addAll(SeedLessonsTransformer.all());
            addAll(SeedLessonsOpenClaw.all());
            addAll(SeedLessonsHarness.all());
            addAll(SeedLessonsPrompt.all());
            addAll(SeedLessonsRagAdvanced.all());
            addAll(SeedLessonsLlamaIndex.all());
            addAll(SeedLessonsMoE.all());
            addAll(SeedLessonsLangGraph.all());
            addAll(SeedLessonsMcp.all());
            addAll(SeedLessonsAiTools.all());
            addAll(SeedLessonsAgentLoop.all());
        }};
    }
}
