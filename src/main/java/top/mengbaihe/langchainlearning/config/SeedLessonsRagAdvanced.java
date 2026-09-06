package top.mengbaihe.langchainlearning.config;

import top.mengbaihe.langchainlearning.entity.Lesson;

import java.util.List;

/**
 * 第八批知识库种子内容：4 篇 RAG 进阶课程（orderIndex 63-66）。
 * 聚焦文档切分、多路召回、重排与端到端调优。
 */
final class SeedLessonsRagAdvanced {

    private SeedLessonsRagAdvanced() {
    }

    static List<Lesson> all() {
        return List.of(
                new Lesson("文档切分深入：从固定长度到语义与父子切分", "RAG 进阶", 63, "高级", """
                        切分质量决定 RAG 上限。系统梳理递归切分、结构感知切分、语义切分与父子块（小查大回）策略。""",
                        """
                        <h2>为什么切分是 RAG 的第一瓶颈</h2>
                        <p>切得太大 → 片段含噪多、浪费 token、相似度被稀释；切得太小 → 语义不完整、答案碎片化。<strong>大量"RAG 效果差"的根因都在切分</strong>，先调它再谈换模型。</p>
                        <h2>四种切分策略，按工程投入排序</h2>
                        <ul>
                        <li><strong>固定长度 + 重叠</strong>：最简单，chunk_size 300~800 字符、overlap 10%~20%，作为基线；</li>
                        <li><strong>结构感知切分</strong>：按文档天然边界（Markdown 标题、代码函数、表格行）切，LangChain 的 <code>MarkdownHeaderTextSplitter</code>、<code>RecursiveCharacterTextSplitter</code>（按 \\n\\n → \\n → 。 递归降级）属于此类 —— <strong>首选方案</strong>；</li>
                        <li><strong>语义切分</strong>：对句子做 Embedding，在语义突变处下刀（相邻句相似度骤降点），贵但边界最准，适合高质量语料；</li>
                        <li><strong>父子块（Parent-Document / Small-to-Big）</strong>：<strong>用小块检索、返回其所属大块</strong> —— 小块向量更聚焦（检索准），大块上下文完整（回答好），兼顾两头，强烈推荐。</li>
                        </ul>
                        <h2>切分时的元数据习惯</h2>
                        <ul>
                        <li>每块带上：来源文件、章节标题、页码/位置 —— 检索时可过滤，回答时可引用；</li>
                        <li>表格、代码块整块保留不切开；</li>
                        <li>给每块拼一段"上下文前缀"（如"《产品手册》第 3 章·退款政策："）再 Embedding，能显著改善指代类片段的召回。</li>
                        </ul>
                        <h2>怎么知道切得好不好</h2>
                        <p>不要凭感觉：用《RAG 评估》课的方法跑 Hit Rate，对 2~3 组切分参数（如 400/80 vs 800/120）做对比实验，<strong>用数据选参</strong>。</p>
                        """),
                new Lesson("多路召回：向量检索 + 关键词检索的混合方案", "RAG 进阶", 64, "高级", """
                        单路召回各有盲区。学习混合检索（Hybrid Search）：向量 + BM25 各补其短，用 RRF 融合两路结果。""",
                        """
                        <h2>单路召回的盲区</h2>
                        <ul>
                        <li><strong>纯向量检索</strong>：懂语义，但<strong>精确词不敏感</strong> —— 搜"GLM-4-Flash 型号"可能召回一堆讲 GLM 的泛泛文章；</li>
                        <li><strong>纯关键词检索（BM25）</strong>：精确匹配强，但不懂同义改写 —— 搜"钱怎么退"匹配不到"退款流程"。</li>
                        </ul>
                        <p>两者的短板恰好互补 —— 这就是<strong>混合检索（Hybrid Search）</strong>存在的理由。</p>
                        <h2>双路并行 + RRF 融合</h2>
                        <pre><code>用户问题 ─┬─ 向量检索（语义路）──→ Top-20 ─┐
          └─ BM25 关键词检索 ──→ Top-20 ─┴─→ RRF 融合排序 → Top-N

RRF 分数 = Σ 1 / (k + rank_i)     # k 常取 60
          （每路按排名倒数计分，两路分数相加）</code></pre>
                        <p><strong>RRF（倒数排名融合）</strong>的好处：不需要把两路的分数归一到同一量纲（向量余弦分和 BM25 分完全不可比），只用排名计算，简单稳健。</p>
                        <h2>LangChain 实现</h2>
                        <pre><code>from langchain.retrievers import EnsembleRetriever
from langchain_community.retrievers import BM25Retriever

bm25 = BM25Retriever.from_documents(chunks, k=10)
vector = vectorstore.as_retriever(search_kwargs={"k": 10})
hybrid = EnsembleRetriever(
    retrievers=[bm25, vector],
    weights=[0.5, 0.5],        # 两路权重
    c=60)                       # RRF 常数</code></pre>
                        <h2>调优要点</h2>
                        <ul>
                        <li>专有名词、型号、编号密集的领域（法律条款、API 文档）加大 BM25 权重；</li>
                        <li>口语化提问多的场景加大向量权重；</li>
                        <li>每路召回 Top-20 再融合取 Top-10，比每路只取 5 条效果好 —— <strong>先保召回量，精排交给下一课的 Rerank</strong>。</li>
                        </ul>
                        """),
                new Lesson("重排（Rerank）：精排的最后一道关卡", "RAG 进阶", 65, "高级", """
                        理解"召回粗排 + 精排"两阶段架构：Cross-Encoder 为何比 Bi-Encoder 准、主流 Reranker 选型与延迟权衡。""",
                        """
                        <h2>两阶段架构：先广撒网，再精挑细选</h2>
                        <pre><code>全库 10 万块 ─召回(向量+BM25)→ 20 块 ─重排(Rerank)→ 3 块 ─→ LLM</code></pre>
                        <p>召回阶段追求"别漏"（快、覆盖广），重排阶段追求"排对"（准、只挑 20 个慢慢比）。这比"一步到位取 Top-3"效果好得多 —— 因为最好的片段经常排在召回结果的第 5~15 位。</p>
                        <h2>Bi-Encoder vs Cross-Encoder</h2>
                        <ul>
                        <li><strong>Bi-Encoder（双塔，召回用）</strong>：问题和文档<strong>分别</strong>编码成向量再比距离。文档可离线预计算，在线只需算问题向量 —— 快，但两段文本没有充分交互，精度有限；</li>
                        <li><strong>Cross-Encoder（交叉编码器，重排用）</strong>：把「问题 + 文档」<strong>拼在一起</strong>送进模型，逐对输出相关分。两段文本在注意力层充分交互，能识别"答案确实在这句话里"的细粒度语义 —— 准，但每对都要跑一次模型，只能用于小候选集（20~100 条）。</li>
                        </ul>
                        <h2>主流 Reranker 选型</h2>
                        <ul>
                        <li><strong>开源</strong>：BGE-Reranker（中英双语，可本地部署，配合 sentence-transformers / LangChain <code>CrossEncoderReranker</code>）；</li>
                        <li><strong>API</strong>：Cohere Rerank、Jina Reranker —— 免运维按量付费；</li>
                        <li><strong>LLM 兜底</strong>：用对话模型对 20 个片段做"相关/不相关"打分（Pointwise），无需额外模型但延迟与成本最高。</li>
                        </ul>
                        <pre><code>from langchain.retrievers import ContextualCompressionRetriever
from langchain_community.cross_encoders import HuggingFaceCrossEncoder
from langchain.retrievers.document_compressors import CrossEncoderReranker

reranker = CrossEncoderReranker(
    model=HuggingFaceCrossEncoder(model_name="BAAI/bge-reranker-base"),
    top_n=3)
retriever = ContextualCompressionRetriever(
    base_compressor=reranker, base_retriever=hybrid_retriever)</code></pre>
                        <h2>成本与延迟权衡</h2>
                        <ul>
                        <li>召回 50 → 重排取 3：效果最好，延迟 +100~300ms（本地 bge-reranker-base）；</li>
                        <li>重排不是免费的重排序玩具：它是<strong>用小模型的时间换大模型的 token</strong> —— 送进 LLM 的片段更少更准，反而省钱；</li>
                        <li>验证价值：对比重排前后的 Hit Rate@3 与端到端回答质量（用评测集！），有效才保留。</li>
                        </ul>
                        """),
                new Lesson("端到端 RAG 调优实战：把 Hit Rate 从 62% 提到 91%", "RAG 进阶", 66, "高级", """
                        一条完整的调优复盘：按"评测定位 → 切分 → 混合召回 → 重排"的顺序逐层优化，每一步用数据说话。""",
                        """
                        <h2>背景与基线</h2>
                        <p>企业内部知识库（600 篇文档）问答机器人，50 题评测集。基线配置：固定 500 字符切分 + 单路向量检索 Top-3 → <strong>Hit Rate@3 仅 62%</strong>。下面按工程顺序逐步优化，每步只改一个变量。</p>
                        <h2>第一步：修切分（62% → 71%）</h2>
                        <ul>
                        <li>固定长度切分 → <strong>Markdown 标题感知切分</strong>，块随章节结构；</li>
                        <li>每块注入上下文前缀（文档名 + 章节路径）；</li>
                        <li>结论：命中提升最大的改动 —— <strong>很多"检索不准"其实是"切碎了语义"</strong>。</li>
                        </ul>
                        <h2>第二步：加混合召回（71% → 79%）</h2>
                        <ul>
                        <li>接入 BM25 与向量双路 + RRF 融合；</li>
                        <li>评测集里 8 道含产品型号的题目全部由 BM25 路补回 —— <strong>关键词路的价值在专有名词</strong>。</li>
                        </ul>
                        <h2>第三步：上重排（79% → 88%）</h2>
                        <ul>
                        <li>召回 Top-20 → BGE-Reranker 精排取 Top-3；</li>
                        <li>正确片段从"第 5~15 位"被顶到前三，Hit Rate@3 直接受益。</li>
                        </ul>
                        <h2>第四步：查询改写补漏（88% → 91%）</h2>
                        <ul>
                        <li>对口语化问题做查询凝练 + Multi-Query 扩展（见《查询改写与 HyDE》）；</li>
                        <li>剩余 9% 失败 case 分析：3 题答案确实不在知识库（正常失败）、2 题表格内容需专用解析 —— <strong>记录到已知问题，不再盲调</strong>。</li>
                        </ul>
                        <h2>复盘：调优的方法论比技巧更重要</h2>
                        <ol>
                        <li><strong>先有评测集</strong>，没有它一切都是盲调；</li>
                        <li><strong>每次只改一个变量</strong>，用 Hit Rate 定位问题在检索层还是生成层；</li>
                        <li><strong>优化顺序固定</strong>：切分 → 召回 → 重排 → 改写，从前往后（便宜的先上）；</li>
                        <li><strong>知道何时停</strong>：剩下的失败属于"知识库本来就没有"，记录而不是死磕。</li>
                        </ol>
                        <blockquote>这份复盘就是前几课的总装车间：切分(63) + 混合召回(64) + 重排(65) + 改写(24) 在一条真实流水线上的协作方式。</blockquote>
                        """)
        );
    }
}
