package top.mengbaihe.langchainlearning.config;

import top.mengbaihe.langchainlearning.entity.Lesson;

import java.util.List;

/**
 * 第二批知识库种子内容：12 篇进阶与实战课程（orderIndex 19-30）。
 */
final class SeedLessonsExtra {

    private SeedLessonsExtra() {
    }

    static List<Lesson> all() {
        return List.of(
                new Lesson("Tokens、上下文窗口与成本", "入门基础", 19, "入门", """
                        理解 token 是什么、上下文窗口如何限制对话长度，学会估算和控制 LLM 应用的调用成本。""",
                        """
                        <h2>Token：模型计量的最小单位</h2>
                        <p>模型不按"字"处理文本，而是按 <strong>token</strong>：英文约 1 token ≈ 0.75 个单词；中文通常 1 个汉字 ≈ 0.5~1.5 个 token（因模型词表而异）。API 按"输入 + 输出"的 token 总量计费。</p>
                        <h2>上下文窗口</h2>
                        <p>模型一次能"看到"的最大 token 数就是<strong>上下文窗口</strong>（如 8K / 32K / 128K）。它装的是：</p>
                        <pre><code>System 提示 + 历史消息 + 检索资料 + 用户问题 + 模型输出</code></pre>
                        <p>任何一项超限都会报错或被截断。RAG 和 Memory 的本质，都是在有限窗口里"装最有价值的内容"。</p>
                        <h2>成本估算方法</h2>
                        <ul>
                        <li>单次调用成本 = 输入 token × 输入单价 + 输出 token × 输出单价；</li>
                        <li>RAG 问答典型用量：系统提示 + 3 个片段 ≈ 1000~2000 输入 token，回答 ≈ 300~800 输出 token；</li>
                        <li>多轮对话注意<strong>历史重复计费</strong>：每轮都重发全部历史，10 轮长对话的输入成本是单轮的数倍。</li>
                        </ul>
                        <h2>省钱技巧</h2>
                        <ul>
                        <li>简单任务（分类、抽取）用小模型（如 glm-4-flash），复杂推理才上大模型；</li>
                        <li>控制 Memory 策略（窗口 / 摘要），避免历史无限增长；</li>
                        <li>检索片段宁缺毋滥，3 个高质量片段胜过 10 个相关片段。</li>
                        </ul>
                        """),
                new Lesson("流式输出与异步调用", "入门基础", 20, "入门", """
                        掌握 stream 流式输出降低首字延迟，理解 ainvoke 异步调用提升并发吞吐。""",
                        """
                        <h2>为什么流式输出很重要</h2>
                        <p>完整回答可能要 5~20 秒，用户盯着白屏会直接流失。<strong>流式输出</strong>让模型边生成边返回，首字延迟降到 1 秒内，体验差距巨大。</p>
                        <pre><code># LCEL 链的流式：逐 token 打印
for chunk in chain.stream({"question": "解释一下 Agent"}):
    print(chunk, end="", flush=True)

# 异步流式（Web 后端常用）
async for chunk in chain.astream({"question": "解释一下 Agent"}):
    print(chunk, end="", flush=True)</code></pre>
                        <h2>批量并发：batch 与 abatch</h2>
                        <p>上百条独立任务（批量摘要、批量分类）用 <code>batch</code> 并发执行：</p>
                        <pre><code>results = chain.batch([{"q": "问题1"}, {"q": "问题2"}, {"q": "问题3"}])</code></pre>
                        <p>注意并发过高会触发 API 限流，配合 <code>max_concurrency</code> 参数控制：</p>
                        <pre><code>chain.batch(inputs, config={"max_concurrency": 5})</code></pre>
                        <h2>异步全家桶</h2>
                        <ul>
                        <li><code>ainvoke</code>：单次异步调用；</li>
                        <li><code>astream</code>：异步流式；</li>
                        <li><code>abatch</code>：异步批量。</li>
                        </ul>
                        <blockquote>经验法则：C 端交互界面必用流式；后台任务用异步 + 受控并发。</blockquote>
                        """),
                new Lesson("多链组合与动态路由", "核心概念", 21, "中级", """
                        用 RunnableLambda、RunnableBranch 与条件边构建分支逻辑，让一个应用按输入动态选择不同处理链。""",
                        """
                        <h2>为什么需要路由</h2>
                        <p>真实应用往往不是一条链走到底：闲聊走轻量链、问答走 RAG 链、计算走工具链。路由 = 按输入特征<strong>动态选择</strong>处理路径。</p>
                        <h2>RunnableLambda：在链中插自定义逻辑</h2>
                        <pre><code>from langchain_core.runnables import RunnableLambda

def length_guard(text: str) -> str:
    return text[:2000]

chain = prompt | length_guard | llm</code></pre>
                        <h2>按条件路由</h2>
                        <pre><code>from langchain_core.runnables import RunnableBranch

branch = RunnableBranch(
    (lambda x: "翻译" in x["q"], translate_chain),
    (lambda x: "计算" in x["q"], math_chain),
    general_chain,   # 兜底分支
)</code></pre>
                        <h2>语义路由：让模型自己分类</h2>
                        <p>条件复杂时，先用一次便宜的分类调用判断意图，再把结果交给 <code>RunnableLambda</code> 分发：</p>
                        <pre><code>classify = (intent_prompt | llm | StrOutputParser())
route = (
    {"intent": classify, "q": RunnablePassthrough()}
    | RunnableLambda(lambda x: chains[x["intent"]])
)
result = route.invoke("帮我算一下 23*7")</code></pre>
                        <h2>自定义 Runnable</h2>
                        <p>需要复用复杂逻辑时，继承 <code>Runnable</code> 实现自定义组件，即可无缝参与 LCEL 的 stream/batch 能力。</p>
                        """),
                new Lesson("提示词版本管理与测试", "核心概念", 22, "中级", """
                        把提示词当代码管理：集中存放、版本化、A/B 对比与回归测试。""",
                        """
                        <h2>提示词是最容易"改坏"的地方</h2>
                        <p>LLM 应用 80% 的效果波动来自提示词改动。一个字的差异可能让解析失败率翻倍 —— 所以提示词需要像代码一样被管理。</p>
                        <h2>集中管理</h2>
                        <ul>
                        <li>提示词统一放 <code>prompts/</code> 目录，独立成 YAML/文本文件，代码里只引用不硬编码；</li>
                        <li>文件名带版本号（<code>rag-answer.v3.yaml</code>），或直接用 Git 管理变更；</li>
                        <li>变量名稳定，模板内容可热更。</li>
                        </ul>
                        <h2>回归测试</h2>
                        <p>维护一个"评测集"（问题 + 期望要点），每次改提示词后批量跑一遍：</p>
                        <pre><code>test_cases = [
    {"q": "退货流程？", "must_contain": ["7天", "申请"]},
    {"q": "发票怎么开？", "must_contain": ["电子发票"]},
]
for case in test_cases:
    answer = rag_chain.invoke(case["q"])
    assert all(kw in answer for kw in case["must_contain"]), case["q"]</code></pre>
                        <h2>A/B 对比</h2>
                        <ul>
                        <li>新旧提示词各跑同一评测集，对比通过率、平均长度、延迟；</li>
                        <li>LangSmith 的 <code>evaluate</code> 可以把两版结果放在同一视图对比；</li>
                        <li>保留每版的评测记录，效果回退时可快速定位是哪次改动引入。</li>
                        </ul>
                        <blockquote>原则：没有跑过评测集的提示词改动，不要上线。</blockquote>
                        """),
                new Lesson("文档加载全攻略：PDF、网页与 Office", "进阶应用", 23, "中级", """
                        按文档类型选择合适的 Loader 与解析策略，避开扫描件、复杂表格等常见坑。""",
                        """
                        <h2>常见 Loader 速查</h2>
                        <ul>
                        <li><strong>TextLoader</strong>：纯文本，记得传 <code>encoding="utf-8"</code>；</li>
                        <li><strong>PyPDFLoader</strong>：按页切分的 PDF 解析，保留页码 metadata；</li>
                        <li><strong>UnstructuredFileLoader</strong>：万能兜底（Word / HTML / Markdown / EML），依赖 unstructured 库；</li>
                        <li><strong>WebBaseLoader</strong>：抓网页正文（配 bs4 过滤导航噪声）；</li>
                        <li><strong>DirectoryLoader</strong>：批量加载整个目录，按 glob 过滤。</li>
                        </ul>
                        <h2>Metadata 是检索的钥匙</h2>
                        <p>每个 Document 都应带上可过滤的元数据：</p>
                        <pre><code>docs = PyPDFLoader("产品手册.pdf").load()
for d in docs:
    d.metadata["product"] = "旗舰版"   # 后续可按此过滤检索</code></pre>
                        <h2>常见的坑</h2>
                        <ul>
                        <li><strong>扫描版 PDF</strong>：无文本层，需要 OCR（Unstructured 的 ocr 模式或先转文字）；</li>
                        <li><strong>复杂表格</strong>：常规解析会打乱行列，优先用专用表格抽取再转为文本描述；</li>
                        <li><strong>网页噪声</strong>：导航栏、页脚会污染检索，加载前先做正文提取；</li>
                        <li><strong>编码问题</strong>：中文文本务必显式 utf-8。</li>
                        </ul>
                        <h2>加载后自检</h2>
                        <pre><code>for d in docs[:3]:
    print(d.metadata, d.page_content[:100])</code></pre>
                        <p>入库前抽样检查内容是否干净，比上线后排查 RAG 答非所问便宜得多。</p>
                        """),
                new Lesson("查询改写与 HyDE：提升检索命中率", "进阶应用", 24, "高级", """
                        用户提问和文档措辞往往不匹配。学习查询改写、多查询扩展与 HyDE 提升召回。""",
                        """
                        <h2>检索失败的头号原因：词汇不匹配</h2>
                        <p>用户问"钱怎么退回来"，文档写"退款流程" —— 向量再近也有距离。<strong>先改写查询，再检索</strong>，是性价比最高的优化。</p>
                        <h2>多查询扩展（Multi Query）</h2>
                        <p>让模型把一个问题改写成多个不同角度的查询，分别检索后合并去重：</p>
                        <pre><code>from langchain.retrievers.multi_query import MultiQueryRetriever

retriever = MultiQueryRetriever.from_llm(
    retriever=vectorstore.as_retriever(), llm=llm)
docs = retriever.invoke("钱怎么退回来？")
# 内部自动生成："退款流程是什么" "如何申请退款" 等多个查询</code></pre>
                        <h2>HyDE：假设文档检索</h2>
                        <p>思路反直觉但有效：先让模型<strong>编一个假想的答案</strong>，拿这个"答案"去检索 —— 因为答案和真实文档的措辞天然接近：</p>
                        <pre><code>hyde_prompt = ChatPromptTemplate.from_template(
    "写一段可能的答案（可以不准确）：{question}")
hyde_chain = hyde_prompt | llm | StrOutputParser()

fake_answer = hyde_chain.invoke({"question": q})
docs = vectorstore.similarity_search(fake_answer, k=3)</code></pre>
                        <h2>压缩与上下文优化</h2>
                        <p>检索到的片段可能很长，<code>ContextualCompressionRetriever</code> 用模型把片段压缩到只保留与问题相关的句子，减少噪声、节省 token。</p>
                        <blockquote>调参顺序建议：先查询改写 → 再调 chunk 大小 → 最后才考虑换 embedding 模型。</blockquote>
                        """),
                new Lesson("RAG 评估与优化：命中率、忠实度与幻觉检测", "进阶应用", 25, "高级", """
                        用检索命中率与答案忠实度量化 RAG 质量，建立"检索层 + 生成层"分开诊断的优化方法。""",
                        """
                        <h2>分两层诊断</h2>
                        <p>RAG 回答不好，先判断是<strong>没检到</strong>还是<strong>没答好</strong>：</p>
                        <ul>
                        <li><strong>检索层指标</strong>：Hit Rate（正确片段是否进 Top-K）、MRR（正确片段的排名倒数均值）；</li>
                        <li><strong>生成层指标</strong>：忠实度（Faithfulness，答案是否只依据检索内容）、答案相关性（是否回应了问题）。</li>
                        </ul>
                        <h2>忠实度检测的简化实现</h2>
                        <p>让评估模型逐句判断答案是否被资料支持：</p>
                        <pre><code>faithfulness_prompt = \"\"\"以下是资料和回答。逐句判断回答是否完全由资料支持，
输出 JSON：{{"supported": [...], "unsupported": [...]}}
资料：{context}
回答：{answer}\"\"\"</code></pre>
                        <p>unsupported 非空即存在幻觉风险。</p>
                        <h2>优化手段对照表</h2>
                        <ul>
                        <li>Hit Rate 低 → 查询改写 / 换 embedding / 调 chunk 大小与重叠；</li>
                        <li>检到了但答错 → 改提示词（强调只依据资料）、减少片段数量、加引用要求；</li>
                        <li>幻觉多 → 降低 temperature、提示词加"资料没有就说不知道"、上线引用溯源。</li>
                        </ul>
                        <h2>持续迭代闭环</h2>
                        <p>线上坏 case → 归因（检索 or 生成）→ 修复 → 加入评测集 → 回归验证。评测集是团队最重要的资产之一。</p>
                        """),
                new Lesson("多轮对话 RAG：会话化检索", "进阶应用", 26, "高级", """
                        解决"它呢？""第二个呢？"这类指代问题：把对话历史融入检索查询（Conversational RAG）。""",
                        """
                        <h2>单轮 RAG 的盲区</h2>
                        <p>用户先问"LangChain 是什么"，再问"<strong>它支持哪些语言？</strong>" —— 直接拿"它支持哪些语言"去检索什么都检不到。<strong>指代消解</strong>是多轮 RAG 的核心难题。</p>
                        <h2>方案：查询重写（问题凝练）</h2>
                        <p>先用模型把"历史 + 新问题"改写成独立完整的问题，再检索：</p>
                        <pre><code>condense_prompt = ChatPromptTemplate.from_messages([
    ("system", "根据对话历史，把用户最新问题改写成一个不依赖上下文、可独立理解的搜索问题。"),
    ("human", "历史：{history}\\n最新问题：{question}"),
])
condense_chain = condense_prompt | llm | StrOutputParser()
standalone_q = condense_chain.invoke({"history": hist_text, "question": q})
# "它支持哪些语言？" → "LangChain 支持哪些编程语言？"
docs = retriever.invoke(standalone_q)</code></pre>
                        <h2>完整链路</h2>
                        <pre><code>新问题 → 查询凝练(带历史) → 检索 → 生成(带历史+资料) → 回答
                     ↑ 只改写检索词，不改用户原话</code></pre>
                        <p>要点：最终提示词里仍保留对话历史（回答口吻连贯），但<strong>检索用凝练后的问题</strong>。</p>
                        <h2>工程细节</h2>
                        <ul>
                        <li>历史裁剪：只带最近 3~5 轮，避免 token 爆炸；</li>
                        <li>凝练失败的兜底：改写结果为空时直接用原始问题检索；</li>
                        <li>会话隔离：以 session_id 存取历史，多用户互不干扰。</li>
                        </ul>
                        """),
                new Lesson("实战：个人知识库问答机器人", "实战案例", 27, "中级", """
                        综合运用文档加载、切分、向量检索与对话记忆，端到端实现一个可用的知识库问答应用。""",
                        """
                        <h2>需求与架构</h2>
                        <p>把本地 Markdown 笔记/PDF 变成可问答的知识库：</p>
                        <pre><code>离线：load → split → embed → 存向量库（persist）
在线：用户问题 → 检索 Top-3 → Prompt(资料+问题) → LLM → 带引用的回答</code></pre>
                        <h2>关键代码骨架</h2>
                        <pre><code># build_kb.py —— 离线建库
loader = DirectoryLoader("./notes", glob="**/*.md")
chunks = RecursiveCharacterTextSplitter(
    chunk_size=400, chunk_overlap=60).split_documents(loader.load())
Chroma.from_documents(chunks, embeddings,
                      persist_directory="./kb").persist()

# app.py —— 在线问答
kb = Chroma(persist_directory="./kb", embedding_function=embeddings)
retriever = kb.as_retriever(search_kwargs={"k": 3})

prompt = ChatPromptTemplate.from_messages([
    ("system", "根据资料回答，并注明引用了哪些文件名：\\n{context}"),
    MessagesPlaceholder("history"),
    ("human", "{question}"),
])

chain = (RunnablePassthrough.assign(
            context=(lambda x: x["question"]) | retriever | format_docs))
        | prompt | llm | StrOutputParser()

chain_with_history = RunnableWithMessageHistory(
    chain, get_session_history,
    input_messages_key="question", history_messages_key="history")</code></pre>
                        <h2>上线前的三个检查</h2>
                        <ul>
                        <li>准备 10 个真实问题跑评测，Hit Rate &lt; 80% 先回去调切分；</li>
                        <li>回答必须带文件名引用，方便用户核对来源；</li>
                        <li>资料更新流程：删除旧向量 → 重新入库（向量库按 source metadata 过滤删除）。</li>
                        </ul>
                        """),
                new Lesson("实战：自动化周报生成器", "实战案例", 28, "中级", """
                        用 Map-Reduce 链汇总多条工作记录生成结构化周报，掌握"分而治之"处理批量内容。""",
                        """
                        <h2>需求</h2>
                        <p>输入一周的零散工作记录（会议纪要、commit 信息、待办清单），输出结构化周报：本周进展 / 数据亮点 / 下周计划 / 风险。</p>
                        <h2>Map-Reduce 策略</h2>
                        <p>内容多到塞不进上下文时，分两步：<strong>Map</strong>（每条记录各自提炼要点）→ <strong>Reduce</strong>（汇总要点生成周报）：</p>
                        <pre><code>map_prompt = ChatPromptTemplate.from_template(
    "从这条工作记录提取：完成事项、量化结果、遗留问题。\\n记录：{log}")
map_chain = map_prompt | llm | StrOutputParser()

reduce_prompt = ChatPromptTemplate.from_template(
    "把以下要点合并成周报，输出 Markdown，含四个板块："
    "本周进展 / 数据亮点 / 下周计划 / 风险求助。\\n\\n{points}")
reduce_chain = reduce_prompt | llm | StrOutputParser()

# 并发执行 Map，再 Reduce
points = map_chain.batch(
    [{"log": log} for log in weekly_logs],
    config={"max_concurrency": 5},
)
report = reduce_chain.invoke({"points": "\\n\\n".join(points)})</code></pre>
                        <h2>结构化输出更实用</h2>
                        <p>如果要写入系统，让周报输出 JSON（配合 <code>with_structured_output</code>），字段：progress、metrics、plans、risks 各为数组。</p>
                        <h2>可复用的模式</h2>
                        <p>Map-Reduce 是处理"内容总量 &gt; 上下文窗口"的通用模式：批量摘要、多文档对比、长文翻译都适用。LangChain 还提供 <code>AnalyzeDocumentChain</code> 与 <code>refine</code>（迭代式精炼）两种变体。</p>
                        """),
                new Lesson("实战：客服工单智能分类与路由", "实战案例", 29, "中级", """
                        用结构化输出做工单分类打标，再按类别路由到不同处理流程，构建可靠的生产级分类链。""",
                        """
                        <h2>需求</h2>
                        <p>客服工单自动打标：类别（退款/物流/账号/其他）、紧急度（P0~P3）、情绪（正面/中性/负面），并按结果路由处理。</p>
                        <h2>结构化分类链</h2>
                        <pre><code>from pydantic import BaseModel, Field
from typing import Literal

class Ticket(BaseModel):
    category: Literal["退款", "物流", "账号", "其他"] = Field(description="工单类别")
    urgency: Literal["P0", "P1", "P2", "P3"] = Field(description="紧急度")
    sentiment: Literal["正面", "中性", "负面"] = Field(description="用户情绪")
    summary: str = Field(description="一句话摘要")

classifier = (ticket_prompt | llm.with_structured_output(Ticket))
ticket: Ticket = classifier.invoke({"text": raw_ticket})</code></pre>
                        <p><code>Literal</code> 枚举杜绝了"模型自造类别"的问题 —— 比自由文本分类可靠得多。</p>
                        <h2>按结果路由</h2>
                        <pre><code>def route(t: Ticket):
    if t.urgency == "P0":
        return escalate_to_human(t)      # P0 直接转人工
    if t.category == "退款":
        return refund_flow(t)
    return faq_bot(t)

branch = RunnableLambda(lambda t: route(t))</code></pre>
                        <h2>质量保障</h2>
                        <ul>
                        <li>用 50~100 条历史工单（人工标注）做评测集，分类准确率 &lt; 90% 别全量上线；</li>
                        <li>低置信度处理：让模型额外输出 confidence 字段，低于阈值转人工；</li>
                        <li>兜底策略：解析失败（极少发生）时走规则关键词分类兜底。</li>
                        </ul>
                        """),
                new Lesson("实战：代码助手与 SQL 问答", "实战案例", 30, "高级", """
                        让 LLM 理解表结构生成可执行 SQL，并安全地执行与解释结果 —— 自然语言查询数据库的完整方案。""",
                        """
                        <h2>Text-to-SQL 的核心：把表结构喂给模型</h2>
                        <pre><code>from langchain_community.utilities import SQLDatabase

db = SQLDatabase.from_uri("sqlite:///sales.db")
table_info = db.get_table_info()   # 建表语句 + 示例行

sql_prompt = ChatPromptTemplate.from_messages([
    ("system", "你是 SQL 专家。根据表结构把问题转成 SQLite 查询。"
               "只输出一条 SQL，不要解释。\\n\\n表结构：\\n{schema}"),
    ("human", "{question}"),
])
sql_chain = sql_prompt | llm | StrOutputParser()

sql = sql_chain.invoke({"schema": table_info, "question": "上个月销售额最高的三个商品"})</code></pre>
                        <h2>安全执行：只读 + 白名单</h2>
                        <p>LLM 生成的 SQL 绝不能直接执行写操作：</p>
                        <ul>
                        <li>数据库账号只授予 <strong>SELECT</strong> 权限，或使用只读副本；</li>
                        <li>执行前校验：SQL 必须以 SELECT 开头，禁止分号后跟第二条语句；</li>
                        <li>限制返回行数（默认 LIMIT 100），防止全表扫描拖垮库。</li>
                        </ul>
                        <pre><code>sql = sql.strip().rstrip(";")
if not sql.upper().startswith("SELECT"):
    raise ValueError("仅允许查询语句")
result = db.run(sql + " LIMIT 100")</code></pre>
                        <h2>让模型解释结果</h2>
                        <pre><code>answer_chain = ChatPromptTemplate.from_messages([
    ("system", "用中文解释查询结果，给出关键数字和一句话结论。"),
    ("human", "问题：{question}\\n结果：{result}"),
]) | llm | StrOutputParser()</code></pre>
                        <h2>进阶方向</h2>
                        <ul>
                        <li>把表结构与业务术语说明（"GMV=成交总额"）一起入向量库，先检索相关表再生成 —— 多表大库必备；</li>
                        <li>记录每次"问题→SQL"对，用户纠正后作为 few-shot 示例，越用越准。</li>
                        </ul>
                        """),
                new Lesson("意图识别：构建任务型对话助手", "进阶应用", 31, "中级", """
                        让助手听懂用户"想做什么"而不是只回答"说了什么"：意图分类、槽位提取与智能体路由的工程实现。""",
                        """
                        <h2>问答助手 vs 任务型助手</h2>
                        <p>普通聊天机器人只会"回答"；任务型助手（Agent）要"办成事"。第一步就是<strong>意图识别（Intent Classification）</strong>：判断用户想做什么 —— 查进度？推荐课程？还是概念提问？</p>
                        <h2>两种实现方式</h2>
                        <ul>
                        <li><strong>规则匹配</strong>：关键词/正则命中意图。零成本、毫秒级、100% 可复现，适合意图少且说法固定的场景；</li>
                        <li><strong>LLM 分类</strong>：用一次便宜的分类调用输出意图标签（配合 <code>with_structured_output</code>），能理解"帮我看看最近学得咋样"这类变体，适合说法自由、意图多的场景。</li>
                        </ul>
                        <h2>槽位提取</h2>
                        <p>意图之外还要提取<strong>参数（槽位）</strong>："学一下 RAG" → 意图=学习课程，槽位 subject="RAG"。LLM 方式可在同一次分类调用里一并输出 JSON：</p>
                        <pre><code>class UserRequest(BaseModel):
    intent: Literal["查进度", "推荐课程", "学课程", "概念问答"]
    subject: str = Field(default="", description="涉及的主题词")

router = (route_prompt | llm.with_structured_output(UserRequest))
req = router.invoke("帮我想想接下来该学点啥")
# intent=推荐课程, subject=""</code></pre>
                        <h2>智能体路由架构</h2>
                        <pre><code>用户消息 → 意图识别 → ┌ 查进度   → 直接查数据库（不调 LLM）
                      ├ 推荐课程 → 检索课程库拼推荐
                      ├ 学课程   → 匹配课程返回入口
                      └ 概念问答 → RAG 问答链</code></pre>
                        <p>关键设计：<strong>能查数据的就不生成</strong> —— 进度、订单、库存这类事实性查询直接走数据库，既省 token 又不会幻觉。</p>
                        <h2>兜底与降级</h2>
                        <ul>
                        <li>规则优先、LLM 兜底（或反之），两级都失败再走通用问答；</li>
                        <li>意图不确定时礼貌澄清："你是想查进度还是想让我推荐课程？"；</li>
                        <li>把识别错误的 case 持续补充进规则与评测集 —— 这就是意图的"学习"过程。</li>
                        </ul>
                        <blockquote>本站的 AI 助手正是这套架构：规则式意图路由 + RAG 问答，可以直接打开「AI 助手」试试"我的学习进度"或"学习 RAG"。</blockquote>
                        """),
                new Lesson("智能体编排：从单 Agent 到多智能体协作", "进阶应用", 32, "高级", """
                        系统学习智能体编排：Plan-and-Execute、Supervisor、Handoff 等模式，理解多智能体如何分工协作。""",
                        """
                        <h2>为什么需要"编排"</h2>
                        <p>单个 Agent 工具一多就容易"迷路"：上下文膨胀、决策质量下降、错误难以定位。<strong>编排（Orchestration）</strong>把复杂任务拆给多个职责单一的 Agent，由一个"调度者"协调它们的执行顺序与数据流转。</p>
                        <h2>四种经典编排模式</h2>
                        <ul>
                        <li><strong>Plan-and-Execute（规划-执行）</strong>：规划 Agent 先拆解任务清单，执行 Agent 逐步完成。适合复杂多步任务，规划一次、执行多次，省 token 且可控；</li>
                        <li><strong>Supervisor（主管模式）</strong>：主管 Agent 根据当前状态决定"下一步交给谁"，各专家 Agent（检索员/写手/审核员）只管自己的事。最常见的多智能体形态；</li>
                        <li><strong>Handoff（交接）</strong>：Agent 之间直接移交控制权，像客服转接 —— 适合"售前→售后→投诉"这种流程化场景；</li>
                        <li><strong>流水线（Pipeline）</strong>：固定顺序的步骤编排，如"改写查询→检索→生成→审核"。最简单也最常用，本站的 AI 助手就是这种模式。</li>
                        </ul>
                        <h2>LangGraph 中的实现</h2>
                        <pre><code>from langgraph.graph import StateGraph, START, END

# 多智能体 = 一张图：节点是 Agent，边是调度规则
graph = StateGraph(AgentState)
graph.add_node("supervisor", supervisor_node)   # 决定下一步给谁
graph.add_node("researcher", researcher_node)   # 检索专家
graph.add_node("writer", writer_node)           # 写作专家

graph.add_edge(START, "supervisor")
graph.add_conditional_edges(
    "supervisor",
    lambda s: s["next"],      # 主管输出：交给谁？
    {"researcher": "researcher", "writer": "writer", "FINISH": END},
)
app = graph.compile()</code></pre>
                        <h2>编排的核心原则</h2>
                        <ul>
                        <li><strong>单一职责</strong>：每个 Agent 的提示词、工具、输出格式只服务一件事；</li>
                        <li><strong>状态显式化</strong>：Agent 之间通过结构化状态传递信息，而非把全部历史塞给每个人；</li>
                        <li><strong>可观察</strong>：每个节点的输入输出、耗时都应可追踪（trace），否则多智能体调试是噩梦；</li>
                        <li><strong>设置预算</strong>：最大迭代轮数、最大 token，防止智能体互相"踢皮球"死循环。</li>
                        </ul>
                        <blockquote>判断标准：先问自己单 Agent + 好提示词能不能解决。能解决就不要上多智能体 —— 编排是复杂度管理手段，不是目的。</blockquote>
                        """),
                new Lesson("实战：解析本站 AI 助手的编排架构", "实战案例", 33, "中级", """
                        用本站的 AI 学习助手做活教材：拆解"意图识别 → 工具/知识检索 → 生成回答"流水线的设计与取舍。""",
                        """
                        <h2>先体验，再拆解</h2>
                        <p>打开「AI 助手」，分别输入："我的学习进度怎么样"、"学习 RAG"、"什么是 LCEL"，观察回答上方的<strong>步骤轨迹</strong> —— 这就是一条真实的编排流水线在执行。</p>
                        <h2>架构图</h2>
                        <pre><code>用户消息
  │
  ├─ ① 意图识别（规则引擎，毫秒级）
  │     ├─ 查进度 ──→ ② 工具：progressService.stats() 查 SQLite
  │     ├─ 推荐课程 → ② 工具：lessonService.searchByTitle() 标题检索
  │     ├─ 学课程   → ② 工具：匹配课程返回入口（未命中→降级到问答链）
  │     └─ 概念问答 → ② 知识检索：关键词 RAG 命中相关教程
  │                       │
  │                       ▼
  └─ ③ 生成回答：本地直答 或 LLM 流式生成
        （每步的名称、详情、耗时以 SSE 事件实时推送到前端）</code></pre>
                        <h2>三个值得学习的设计取舍</h2>
                        <ul>
                        <li><strong>规则优先于模型</strong>：查进度、推课程是结构化意图，查数据库比让 LLM 生成更准、更快、零成本。LLM 只在真正的开放性问答上场；</li>
                        <li><strong>标题检索优先于全文检索</strong>：推荐课程时先匹配标题/摘要，避免"RAG"这个词碰巧出现在无关课文正文里造成误推荐 —— 检索层级决定结果质量；</li>
                        <li><strong>每一步都可观察</strong>：意图、工具调用、命中了哪些教程、耗时多少，全部作为 SSE 事件展示。可观察性不是可选项，是多智能体系统的生命线。</li>
                        </ul>
                        <h2>动手改造建议</h2>
                        <ol>
                        <li>加一个"生成练习题"意图：识别"出几道题"，用 LLM 基于当前课程生成练习；</li>
                        <li>把规则意图替换为 LLM 结构化分类（with_structured_output），对比两者的误判率与延迟；</li>
                        <li>给编排链加一个"审核节点"：回答生成后自检是否引用了真实课程链接。</li>
                        </ol>
                        """)
        );
    }
}
