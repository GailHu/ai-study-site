package top.mengbaihe.langchainlearning.config;

import top.mengbaihe.langchainlearning.entity.Lesson;

import java.util.List;

/**
 * 第四批知识库种子内容：6 篇 Transformer 架构深度课程（orderIndex 42-47）。
 */
final class SeedLessonsTransformer {

    private SeedLessonsTransformer() {
    }

    static List<Lesson> all() {
        return List.of(
                new Lesson("Transformer 全景：一张图看懂架构", "Transformer 架构", 42, "中级", """
                        自顶向下拆解 Transformer 的整体结构：输入嵌入、注意力层、前馈网络与残差连接，建立完整的架构心智模型。""",
                        """
                        <h2>先记住一句话</h2>
                        <p>Transformer = <strong>输入嵌入 + N 层相同结构的块（注意力 + 前馈网络）+ 输出头</strong>。所有大模型，无论叫 GPT 还是 GLM，内核都是这个结构的变体。</p>
                        <h2>数据流全景</h2>
                        <pre><code>"你好世界"
   ↓ Tokenizer 切词        → [你, 好, 世, 界]
   ↓ 词嵌入(Embedding)      → 4 个向量
   ↓ + 位置编码             → 让模型知道词序
   │
   ↓ ┌── Transformer Block × N ──┐
   ↓ │   自注意力层（词与词交换信息）│
   ↓ │   前馈网络 FFN（逐向量加工）  │
   ↓ │   残差连接 + 层归一化 ×2     │
   ↓ └───────────────────────────┘
   ↓ 输出头（Linear + Softmax）→ 下一个词的概率分布</code></pre>
                        <h2>三个保持训练稳定的"工程三件套"</h2>
                        <ul>
                        <li><strong>残差连接（Residual）</strong>：每个子层的输出 = 子层(输入) + 输入，梯度可以"抄近道"直通底层，几十上百层也能训得动；</li>
                        <li><strong>层归一化（LayerNorm）</strong>：把每层输出拉回稳定分布，防止数值爆炸；</li>
                        <li><strong>缩放点积</strong>：注意力分数除以 √d，防止 softmax 饱和。</li>
                        </ul>
                        <h2>为什么这个架构能"变大"</h2>
                        <ul>
                        <li>注意力层天然<strong>并行</strong>（不像 RNN 要逐词算），GPU 利用率高；</li>
                        <li>结构高度统一，堆层数、加参数就能稳定涨点 —— "规模化定律"的物理基础。</li>
                        </ul>
                        <blockquote>后续课程将逐个放大这些组件：自注意力的 Q/K/V、多头机制、位置编码，以及它们在推理时的优化。</blockquote>
                        """),
                new Lesson("自注意力机制：Q、K、V 详解", "Transformer 架构", 43, "高级", """
                        深入 Transformer 的心脏——自注意力：Query/Key/Value 的直觉与矩阵运算，手推一遍注意力分数。""",
                        """
                        <h2>一个直觉：图书馆检索</h2>
                        <p>理解"猫追老鼠，它跑得很快"里的"它"指谁？每个词会发出<strong>查询（Query）</strong>"我在找我的指代对象"，每个词挂着<strong>键（Key）</strong>"我是名词/主语…"和<strong>值（Value）</strong>"我的语义内容"。Q 和 K 匹配度高的词，其 V 就被大量吸收 —— "它"通过注意力直接"看到"了"老鼠"。</p>
                        <h2>矩阵运算全过程</h2>
                        <pre><code>输入 X (n×d) 分别乘三个权重矩阵：
Q = X·Wq    K = X·Wk    V = X·Wv

注意力分数 = softmax( Q·Kᵀ / √d ) · V
             └─ 相关性打分 ─┘ └ 加权取值 ┘</code></pre>
                        <ol>
                        <li><strong>Q·Kᵀ</strong>：n×n 的相关性矩阵，第 i 行第 j 列 = 第 i 个词对第 j 个词的关注度原始分；</li>
                        <li><strong>/√d</strong>：维度大时点积值过大，softmax 会饱和，缩放保持梯度健康；</li>
                        <li><strong>softmax</strong>：每行归一化成总和为 1 的注意力分布；</li>
                        <li><strong>乘 V</strong>：每个词的新表示 = 全句词向量的加权平均，权重就是注意力分布。</li>
                        </ol>
                        <h2>关键性质</h2>
                        <ul>
                        <li><strong>全连接一步到位</strong>：任意两词直接交互，长距离依赖不再"层层传话"；</li>
                        <li><strong>动态权重</strong>：普通神经网络的权重是训练后固定的，注意力的"权重"随每个输入动态计算 —— 这是它强大的根源；</li>
                        <li><strong>计算量 O(n²)</strong>：n 是序列长度 —— 这也是长上下文昂贵的根本原因（见推理优化课）。</li>
                        </ul>
                        <h2>自注意力 vs 交叉注意力</h2>
                        <p>Q、K、V 来自同一个序列叫<strong>自注意力</strong>；Q 来自解码端、K/V 来自编码端（如翻译时看原文）叫<strong>交叉注意力</strong>。</p>
                        """),
                new Lesson("多头注意力与位置编码", "Transformer 架构", 44, "高级", """
                        理解为什么需要"多头"并行关注不同子空间，以及各类位置编码（绝对/相对/RoPE）的设计动机。""",
                        """
                        <h2>多头注意力：多双眼睛看句子</h2>
                        <p>一组 Q/K/V 只能捕捉一种关系。把 d 维空间切成 h 份，各自独立做注意力再拼接：</p>
                        <pre><code>head_i = Attention(Q·Wqⁱ, K·Wkⁱ, V·Wvⁱ)
MultiHead = Concat(head_1 … head_h) · Wo</code></pre>
                        <p>实践发现各头会<strong>自发分工</strong>：有的头盯语法关系（主谓）、有的盯指代、有的盯相邻词。相当于 CNN 用多个卷积核提取不同特征 —— 多样性带来更强的表示能力。</p>
                        <h2>位置编码：Transformer 的"盲点"补丁</h2>
                        <p>注意力本身对词序完全无感（"猫咬狗"和"狗咬猫"算出来一样），必须显式注入位置信息：</p>
                        <ul>
                        <li><strong>正弦位置编码</strong>（原始论文）：不同频率的 sin/cos 直接加上词向量，简单但固定；</li>
                        <li><strong>可学习绝对位置编码</strong>：每个位置一个可训练向量（BERT/GPT-2），超出训练长度就失效；</li>
                        <li><strong>相对位置 / RoPE 旋转位置编码</strong>：把相对距离编码进注意力计算本身。现代大模型主流（LLaMA、Qwen、GLM 系列），外推到更长序列更友好 —— 长上下文扩展（如 RoPE 缩放）都基于它。</li>
                        </ul>
                        <h2>与 LLM 应用的连接</h2>
                        <ul>
                        <li>模型宣称的"上下文窗口 128K"，上限由位置编码方案与其外推能力决定；</li>
                        <li>RAG 中文档块的位置、顺序信息，最终靠这些编码进入模型。</li>
                        </ul>
                        """),
                new Lesson("Encoder 与 Decoder：从 BERT 到 GPT", "Transformer 架构", 45, "高级", """
                        区分三大架构流派——仅编码器、仅解码器、编码解码器，理解 BERT 与 GPT 的训练目标差异及各自适用场景。""",
                        """
                        <h2>原始 Transformer 是"编码器-解码器"</h2>
                        <p>机器翻译场景：编码器把源语言压成表示，解码器基于它逐词生成目标语言。后来研究者发现两个部分各自都能独当一面，演化出三大流派：</p>
                        <h2>三大架构流派</h2>
                        <ul>
                        <li><strong>仅编码器（BERT 系）</strong>：双向注意力，训练目标是"完形填空"（遮住词猜词）。擅长<strong>理解类</strong>任务：分类、实体识别、句子相似度 —— <strong>Embedding 模型（RAG 检索用的）多是它的后代</strong>；</li>
                        <li><strong>仅解码器（GPT 系）</strong>：单向因果注意力（只看前文），训练目标是"预测下一个词"。擅长<strong>生成类</strong>任务 —— 你在 LangChain 里调用的 ChatModel 全部属于这一类；</li>
                        <li><strong>编码器-解码器（T5 系）</strong>：兼顾理解与生成，翻译、摘要等"输入→输出"映射任务表现稳健。</li>
                        </ul>
                        <h2>因果掩码：GPT 的关键开关</h2>
                        <p>仅解码器架构在注意力矩阵上加了<strong>下三角掩码</strong>：第 i 个词只能看到 1..i 的词。这保证了生成时"未来信息不泄露"，也让训练（一次算全句）与推理（逐词生成）目标一致。</p>
                        <h2>选型启示（应用开发者视角）</h2>
                        <ul>
                        <li>做 RAG 检索 / 文本分类 → BERT 系或基于它的 Embedding 模型（便宜、快）；</li>
                        <li>做问答、生成、Agent → GPT 系对话模型；</li>
                        <li>本地小任务两难时 → 先试小参数 GPT 系，通用性最好。</li>
                        </ul>
                        """),
                new Lesson("Tokenizer：文本如何变成模型输入", "Transformer 架构", 46, "中级", """
                        理解 BPE 分词的工作原理，学会估算与优化 token 消耗——它直接决定你的 API 账单和上下文余量。""",
                        """
                        <h2>模型不认识"字"，只认识 token</h2>
                        <p>文本进入模型前要经过 <strong>Tokenizer</strong> 切成子词单元并映射为整数 ID。主流算法是 <strong>BPE（字节对编码）</strong>：从字符开始，迭代把最高频的相邻单元合并成词表条目 —— 高频词整体成 token，低频词拆成子词。</p>
                        <pre><code>"unbelievable" → ["un", "believ", "able"]   （低频长词拆开）
"the"          → ["the"]                     （高频词整存）</code></pre>
                        <h2>中文的 token 特点</h2>
                        <ul>
                        <li>词表含中文越多的模型（GLM、Qwen 等），中文普遍越省 token；</li>
                        <li>粗略估算：英文 1 token ≈ 0.75 词；中文 1 token ≈ 0.5~1 个汉字，视模型词表浮动。</li>
                        </ul>
                        <h2>为什么应用开发者必须懂它</h2>
                        <ul>
                        <li><strong>账单</strong>：API 按输入+输出 token 计费；</li>
                        <li><strong>上下文窗口</strong>：System Prompt + 历史 + RAG 资料 + 回答全都要塞进窗口，token 数就是硬约束；</li>
                        <li><strong>行为差异</strong>：模型偶尔在 token 边界犯错（数单词字母、中英混排空格），提示词层面规避即可；</li>
                        <li><strong>截断策略</strong>：Memory 裁剪、RAG 片段数选择，本质都是 token 预算分配。</li>
                        </ul>
                        <h2>实用工具</h2>
                        <pre><code>pip install tiktoken
import tiktoken
enc = tiktoken.get_encoding("cl100k_base")
print(len(enc.encode("检索增强生成")))</code></pre>
                        <blockquote>工程习惯：在链路里为每个环节设 token 预算（提示 500 / 资料 2000 / 历史 1000 / 回答 800），超预算先裁资料再裁历史。</blockquote>
                        """),
                new Lesson("推理加速：KV Cache、GQA 与长上下文", "Transformer 架构", 47, "高级", """
                        理解大模型推理为什么慢、KV Cache 如何加速、GQA/MQA 如何省显存，以及流式输出首字延迟的来源。""",
                        """
                        <h2>自回归生成：一步一token</h2>
                        <p>解码器模型逐词生成：每生成一个词，都要把"全部已有序列"再算一遍注意力。没有优化的话，生成 n 个词的注意力计算量是 O(n²) 级 —— 流式输出时你也确实看到 token 一个个蹦出来。</p>
                        <h2>KV Cache：用显存换时间</h2>
                        <p>关键观察：已生成词的 K、V 向量<strong>永远不变</strong>，没必要重算。把它们缓存起来，每步只需计算新词的 Q/K/V：</p>
                        <ul>
                        <li>每步注意力从 O(n²·d) 降到 O(n·d)；</li>
                        <li>代价：显存占用随序列长度线性增长 —— 这就是<strong>长对话/长文档占显存</strong>的原因；</li>
                        <li>对话中途修改了早期消息（如编辑历史），缓存失效必须重算。</li>
                        </ul>
                        <h2>MQA / GQA：给 KV Cache 减肥</h2>
                        <p>标准多头注意力里每个头都有独立 K/V，缓存体积 = 层数 × 头数 × 长度 × 维度。优化思路：</p>
                        <ul>
                        <li><strong>MQA（多查询注意力）</strong>：所有头共享一组 K/V，缓存直降 h 倍，但质量略降；</li>
                        <li><strong>GQA（分组查询注意力）</strong>：折中方案，若干头共享一组 K/V —— LLaMA-2/3 等现代模型的主流选择。</li>
                        </ul>
                        <h2>长上下文的代价链</h2>
                        <p>128K 窗口听起来美好，但注意力计算 O(n²)、KV Cache 线性膨胀、RoPE 外推精度下降，三者决定了"长上下文又慢又贵"。应用层的对策正是本站讲过的：<strong>RAG 只送最相关的片段，而不是把整个知识库塞给模型</strong>；Memory 用窗口/摘要策略裁剪历史。</p>
                        <blockquote>理解推理成本结构，你才能真正看懂"为什么流式首字要 1 秒""为什么长对话越聊越慢"—— 优化的空间都在架构里。</blockquote>
                        """)
        );
    }
}
