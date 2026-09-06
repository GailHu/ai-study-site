package top.mengbaihe.langchainlearning.config;

import top.mengbaihe.langchainlearning.entity.Lesson;

import java.util.List;

/**
 * 第九批知识库种子内容：7 篇 LlamaIndex 课程（orderIndex 67-73），从入门到精通。
 */
final class SeedLessonsLlamaIndex {

    private SeedLessonsLlamaIndex() {
    }

    static List<Lesson> all() {
        return List.of(
                new Lesson("LlamaIndex 是什么：连接私有数据与 LLM 的数据框架", "LlamaIndex", 67, "入门", """
                        认识与 LangChain 并肩的另一大框架：LlamaIndex 的定位、五阶段生命周期，以及它和 LangChain 的分工。""",
                        """
                        <h2>一句话定位</h2>
                        <p><strong>LlamaIndex</strong>（🦙，原名 GPT Index）是一个专注"数据接入"的 LLM 应用框架：把你的文档、数据库、API 等<strong>私有数据</strong>变成大模型可查询、可对话的知识源。如果说 LangChain 是"编排框架"，LlamaIndex 更像"<strong>数据框架</strong>"—— RAG 是它的主场。</p>
                        <h2>五阶段生命周期</h2>
                        <pre><code>① Loading 加载   → 文档/数据库/API 接入（300+ Data Connectors）
② Indexing 索引  → 切分、嵌入、构建索引
③ Storing 存储   → 向量库/文档存储持久化
④ Querying 查询  → Query Engine 检索问答 / Chat Engine 对话
⑤ Evaluation 评估→ 忠实度、相关性打分</code></pre>
                        <h2>最小示例：十行跑通 RAG</h2>
                        <pre><code>pip install llama-index</code></pre>
                        <pre><code>from llama_index.core import VectorStoreIndex, SimpleDirectoryReader

docs = SimpleDirectoryReader("./data").load_data()   # ① 加载
index = VectorStoreIndex.from_documents(docs)        # ② 索引
query_engine = index.as_query_engine()               # ④ 查询引擎
resp = query_engine.query("这份文档的核心结论是什么？")
print(resp)</code></pre>
                        <h2>和 LangChain 怎么分工</h2>
                        <ul>
                        <li><strong>RAG 为主、数据源复杂</strong> → LlamaIndex 上手最快，索引与检索抽象最完善；</li>
                        <li><strong>复杂编排、多系统串联</strong> → LangChain / LangGraph 更顺手；</li>
                        <li>两者可以混用：用 LlamaIndex 建索引，把它的 Retriever 当作 LangChain 的检索器使用。</li>
                        </ul>
                        """),
                new Lesson("核心概念：Document、Node 与 IngestionPipeline", "LlamaIndex", 68, "中级", """
                    掌握 LlamaIndex 的数据原子：Document 与 Node 的关系，以及用 IngestionPipeline 编排切分、嵌入与存储。""",
                    """
                        <h2>Document 与 Node</h2>
                        <ul>
                        <li><strong>Document</strong>：一份完整数据的容器（PDF、网页、数据库行），携带 content 与 metadata；</li>
                        <li><strong>Node</strong>：Document 切分后的块（Chunk），是索引与检索的<strong>最小单位</strong>，并保留指向父文档的引用与位置信息。</li>
                        </ul>
                        <pre><code>from llama_index.core import Document
from llama_index.core.node_parser import SentenceSplitter

doc = Document(text="很长的文档内容……", metadata={"source": "handbook.pdf"})
nodes = SentenceSplitter(chunk_size=512, chunk_overlap=50).get_nodes_from_documents([doc])
print(len(nodes), nodes[0].metadata)</code></pre>
                        <h2>IngestionPipeline：把数据加工流水线化</h2>
                        <pre><code>from llama_index.core.ingestion import IngestionPipeline
from llama_index.core.node_parser import SentenceSplitter
from llama_index.embeddings.openai import OpenAIEmbedding
from llama_index.vector_stores.qdrant import QdrantVectorStore

pipeline = IngestionPipeline(
    transformations=[
        SentenceSplitter(chunk_size=512, chunk_overlap=50),  # 切分
        OpenAIEmbedding(),                                   # 嵌入
        QdrantVectorStore(...)                               # 入库
    ])
pipeline.run(documents=docs)</code></pre>
                        <h2>两个实用特性</h2>
                        <ul>
                        <li><strong>缓存与增量</strong>：Pipeline 自动记录每个 Document 的处理指纹，重复运行只处理新增/变更内容 —— 文档库天天更新的场景省时省钱；</li>
                        <li><strong>元数据即过滤条件</strong>：给 Node 挂 metadata（部门/日期/权限），查询时可按条件过滤 —— 多租户 RAG 的基础。</li>
                        </ul>
                        <blockquote>对照本站 RAG 课程：Document/Node ≈ Document/Chunk，IngestionPipeline ≈ 「加载→切分→嵌入→入库」的官方流水线封装。</blockquote>
                        """),
                new Lesson("索引全景：不止向量索引", "LlamaIndex", 69, "中级", """
                    VectorStoreIndex 之外还有 SummaryIndex、TreeIndex、KeywordTableIndex——不同索引适配不同查询形态。""",
                    """
                        <h2>索引 = 数据的组织方式</h2>
                        <p>同样一批 Node，组织方式不同，检索形态就不同。LlamaIndex 把"组织方式"抽象成了多种索引：</p>
                        <ul>
                        <li><strong>VectorStoreIndex（最常用）</strong>：每个 Node 嵌入成向量，按语义相似度检索 —— 标准 RAG 首选；</li>
                        <li><strong>SummaryIndex（原 ListIndex）</strong>：顺序保存全部 Node，查询时<strong>遍历所有块</strong>让模型总结 —— 适合"全文总结"类任务，与查询内容无关；</li>
                        <li><strong>TreeIndex</strong>：自底向上把 Node 逐层摘要成树，查询时沿树下行 —— 适合长文档的层次化概览；</li>
                        <li><strong>KeywordTableIndex</strong>：从每个 Node 抽取关键词建倒排表 —— 关键词匹配型查询；</li>
                        <li><strong>KnowledgeGraphIndex</strong>：抽取实体关系构建知识图谱索引 —— 多跳关系推理场景（成本较高）。</li>
                        </ul>
                        <h2>组合玩法：多索引协作</h2>
                        <p>同一份文档可以同时建 VectorStoreIndex（细粒度问答）与 SummaryIndex（整体摘要），再用<strong>路由器（Router）</strong>按问题类型分发：问细节走向量、要总结走向量列表 —— 这是 LlamaIndex 处理复杂知识库的惯用招式。</p>
                        <h2>选型口诀</h2>
                        <blockquote>默认向量索引；要全文总结用 Summary；文档极长且要结构化概览试 Tree；实体关系密集再上图 —— 不要为了炫技上图。</blockquote>
                        """),
                new Lesson("查询引擎与聊天引擎：Query Engine vs Chat Engine", "LlamaIndex", 70, "中级", """
                    掌握两种查询入口的差异：单轮问答的 Query Engine 与带记忆多轮对话的 Chat Engine，以及响应合成模式。""",
                    """
                        <h2>Query Engine：单轮深度问答</h2>
                        <pre><code>query_engine = index.as_query_engine(
    similarity_top_k=3,
    response_mode="compact")
resp = query_engine.query("退货流程是什么？")
print(resp)                       # 合成后的回答
print(resp.source_nodes)          # 引用的来源块（可溯源）</code></pre>
                        <p><strong>response_mode（响应合成模式）</strong>决定检索到的多块内容如何喂给模型：</p>
                        <ul>
                        <li><code>compact</code>（默认）：尽量把块塞满一次调用 —— 省钱、常用；</li>
                        <li><code>refine</code>：逐块迭代润色答案 —— 答案更精细，调用次数多；</li>
                        <li><code>tree_summarize</code>：分组建树再汇总 —— 适合总结类任务。</li>
                        </ul>
                        <h2>Chat Engine：带记忆的多轮对话</h2>
                        <pre><code>chat_engine = index.as_chat_engine(
    chat_mode="condense_question",   # 历史凝练模式
    verbose=True)
print(chat_engine.chat("这个知识库讲什么？"))
print(chat_engine.chat("刚才说的第 2 点展开讲讲"))   # 能理解"刚才"</code></pre>
                        <p><code>condense_question</code> 模式与本站《多轮对话 RAG》课思路一致：先用水对话历史凝练出独立问题，再检索回答。</p>
                        <h2>源码溯源：生产必备</h2>
                        <p>响应对象携带 <code>source_nodes</code>（来源块 + 相似度分 + metadata），前端可以展示"答案依据"——这是消除用户疑虑、便于核对的关键特性，强烈建议打开。</p>
                        """),
                new Lesson("检索进阶：Retriever、Postprocessor 与重排", "LlamaIndex", 71, "高级", """
                    组合 Retriever 接口、Node Postprocessor 与 Reranker，在 LlamaIndex 中复刻完整的检索优化流水线。""",
                    """
                        <h2>检索是可组合的流水线</h2>
                        <p>LlamaIndex 把检索拆成两个可插拔环节：<strong>Retriever（取回候选）</strong> + <strong>Node Postprocessor（后处理）</strong>，可以像搭积木一样组合。</p>
                        <h2>常用 Postprocessor</h2>
                        <ul>
                        <li><strong>SimilarityPostprocessor</strong>：丢弃相似度低于阈值的块 —— 挡垃圾结果；</li>
                        <li><strong>KeywordNodePostprocessor</strong>：必须包含/排除关键词；</li>
                        <li><strong>SentenceTransformerRerank</strong>：交叉编码器重排 —— 与本站《重排》课完全同源；</li>
                        <li><strong>MetadataReplacementPostProcessor</strong>：配合"小块检索、替换成父块内容"（父子块策略）。</li>
                        </ul>
                        <pre><code>from llama_index.core.postprocessor import (
    SimilarityPostprocessor, SentenceTransformerRerank)

query_engine = index.as_query_engine(
    similarity_top_k=10,
    node_postprocessors=[
        SimilarityPostprocessor(similarity_cutoff=0.3),
        SentenceTransformerRerank(model="cross-encoder/ms-marco-MiniLM-L-6-v2",
                                  top_n=3),
    ])</code></pre>
                        <h2>进阶检索器</h2>
                        <ul>
                        <li><strong>Auto-Retrieval</strong>：让 LLM 从用户问题中推断元数据过滤条件（"最近三个月的财报" → 自动加 date 过滤）；</li>
                        <li><strong>QueryFusionRetriever</strong>：多查询扩展 + 多路融合 —— 对应本站《查询改写与 HyDE》与《多路召回》；</li>
                        <li><strong>Recursive Retriever</strong>：检索命中块后顺着其引用/大纲继续检索相关块。</li>
                        </ul>
                        <blockquote>你会发现：本站 RAG 进阶模块讲的所有优化手段，在 LlamaIndex 里都有官方组件——换框架不换方法论。</blockquote>
                        """),
                new Lesson("LlamaIndex 的 Agent 与 Workflows", "LlamaIndex", 72, "高级", """
                    让索引长出手脚：FunctionTool 包装查询引擎、ReActAgent 调度多索引，以及事件驱动的 Workflows。""",
                    """
                        <h2>把查询引擎变成工具</h2>
                        <p>LlamaIndex 的 Agent 思路：每个 QueryEngine / Retriever 都可以包装成<strong>工具（Tool）</strong>，由 Agent 决定调用哪个：</p>
                        <pre><code>from llama_index.core.tools import QueryEngineTool

finance_tool = QueryEngineTool.from_defaults(
    query_engine=finance_index.as_query_engine(),
    name="finance_docs",
    description="回答财务制度相关问题")
hr_tool = QueryEngineTool.from_defaults(
    query_engine=hr_index.as_query_engine(),
    name="hr_docs",
    description="回答人事制度相关问题")

from llama_index.core.agent import ReActAgent
agent = ReActAgent.from_tools([finance_tool, hr_tool], verbose=True)
agent.chat("报销流程是什么？出差补贴标准呢？")   # 自动分别查两个库</code></pre>
                        <p><strong>description 就是路由依据</strong>——与本站《意图识别》课的槽位路由思想一致，只是路由决策交给了模型。</p>
                        <h2>常见工具类型</h2>
                        <ul>
                        <li><strong>QueryEngineTool</strong>：知识库问答；</li>
                        <li><strong>FunctionTool</strong>：包装任意 Python 函数（查数据库、调 API）；</li>
                        <li>第三方集成：搜索、SQL、代码解释器等现成工具。</li>
                        </ul>
                        <h2>Workflows：事件驱动的编排</h2>
                        <p>复杂多步流程（抽取→校验→汇总）推荐用 <strong>Workflows</strong>：用事件（Event）驱动步骤（Step），每个步骤监听/发出事件，天然支持分支、循环与流式中间结果 —— 定位类似 LangGraph，是 LlamaIndex 的编排层。</p>
                        <pre><code>from llama_index.core.workflow import Workflow, step, Event

class IngestedEvent(Event): ...
class DoneEvent(Event): ...

class MyFlow(Workflow):
    @step
    async def ingest(self, ev: IngestedEvent) -> DoneEvent:
        ...   # 每个步骤一个函数，事件串联</code></pre>
                        <blockquote>选型提示：简单工具循环用 Agent 即可；有分支/循环/人工介入的流程上 Workflows。</blockquote>
                        """),
                new Lesson("精通之路：LlamaIndex vs LangChain 选型与综合实战", "LlamaIndex", 73, "高级", """
                    用一个企业知识库项目贯通全模块：完整代码走查 + 两框架选型决策表 + 继续精进的学习地图。""",
                    """
                        <h2>综合实战：企业知识库问答（LlamaIndex 全家桶版）</h2>
                        <pre><code># 1. 摄取：结构感知切分 + 增量入库
pipeline = IngestionPipeline(transformations=[
    MarkdownNodeParser(),                 # 按标题层级切
    SentenceSplitter(chunk_size=512, chunk_overlap=50),
    embed_model,
    vector_store])
pipeline.run(documents=docs)

# 2. 检索优化：混合思路 + 重排 + 元数据过滤
retriever = QueryFusionRetriever([vector_retriever, bm25_retriever],
                                 similarity_top_k=10)
query_engine = index.as_query_engine(
    retriever=retriever,
    node_postprocessors=[
        SentenceTransformerRerank(top_n=3)])

# 3. 多库路由：财务/人事/技术三个索引 → Agent 工具
agent = ReActAgent.from_tools([finance_tool, hr_tool, tech_tool])

# 4. 对话入口：多轮 + 溯源
chat_engine = index.as_chat_engine(chat_mode="condense_question")</code></pre>
                        <p>对照《端到端 RAG 调优实战》：<strong>方法论完全一致</strong>，只是每个环节换用了 LlamaIndex 的官方组件。</p>
                        <h2>选型决策表</h2>
                        <table>
                        <tr><th>场景</th><th>推荐</th><th>理由</th></tr>
                        <tr><td>文档 RAG、复杂数据源接入</td><td>LlamaIndex</td><td>索引/检索抽象最完善，摄取管线开箱即用</td></tr>
                        <tr><td>多系统编排、复杂 Agent 流程</td><td>LangChain / LangGraph</td><td>生态广、状态机编排更强</td></tr>
                        <tr><td>结构化输出、提示工程细控</td><td>两者皆可</td><td>能力相当，看团队熟悉度</td></tr>
                        <tr><td>混合项目</td><td>两者混用</td><td>LlamaIndex 建索引，Retriever 桥接进 LangChain 链</td></tr>
                        </table>
                        <h2>继续精进的学习地图</h2>
                        <ul>
                        <li><strong>LlamaParse</strong>：官方文档解析服务，复杂 PDF/表格的解析质量远超开源方案；</li>
                        <li><strong>LlamaCloud</strong>：托管的摄取与索引服务，省去自运维向量库；</li>
                        <li><strong>评估</strong>：faithfulness / relevancy 指标自动评分，配合本站《RAG 评估》方法论闭环；</li>
                        <li><strong>多模态</strong>：图像、表格的 Multi-Modal 索引与查询。</li>
                        </ul>
                        <blockquote>学完本模块你已掌握两大框架。记住：框架会变，RAG 与 Agent 的方法论不变——这正是本站全部课程想交给你的东西。</blockquote>
                        """)
        );
    }
}
