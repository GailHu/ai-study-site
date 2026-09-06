package top.mengbaihe.langchainlearning.config;

import top.mengbaihe.langchainlearning.entity.Lesson;

import java.util.List;

/**
 * 第三批知识库种子内容：8 篇机器学习基础课程（orderIndex 34-41），
 * 作为学习 LangChain / LLM 应用开发的前置知识板块。
 */
final class SeedLessonsML {

    private SeedLessonsML() {
    }

    static List<Lesson> all() {
        return List.of(
                new Lesson("机器学习是什么：从写规则到学规律", "机器学习基础", 34, "入门", """
                        理解机器学习的本质——用数据学出规律代替手写规则，掌握三大学习范式与核心术语。""",
                        """
                        <h2>从"写规则"到"学规律"</h2>
                        <p>传统编程是<strong>人写规则</strong>：垃圾邮件？检查是否包含"中奖"。但规则永远写不完、写不死。<strong>机器学习（ML）</strong>反过来：给机器大量"邮件 + 是否垃圾"的样本，让它<strong>自己学出判断规律</strong>。</p>
                        <pre><code>传统编程：  规则 + 数据 → 答案
机器学习：  数据 + 答案 → 规则（模型）</code></pre>
                        <h2>三大学习范式</h2>
                        <ul>
                        <li><strong>监督学习</strong>：有标准答案的样本训练（分类、回归）—— 本站"工单分类"实战就是它；</li>
                        <li><strong>无监督学习</strong>：没有标签，自己发现结构（聚类、降维）—— 文档聚类常用；</li>
                        <li><strong>强化学习</strong>：试错 + 奖励信号学策略 —— RLHF 让大模型对齐人类偏好。</li>
                        </ul>
                        <h2>核心术语速览</h2>
                        <ul>
                        <li><strong>特征（Feature）</strong>：描述样本的属性输入；</li>
                        <li><strong>模型（Model）</strong>：从特征到预测的映射函数；</li>
                        <li><strong>训练（Training）</strong>：用数据调整模型参数的过程；</li>
                        <li><strong>泛化（Generalization）</strong>：模型在没见过的数据上的表现 —— 这是唯一重要的指标。</li>
                        </ul>
                        <h2>和 LLM 应用的关系</h2>
                        <p>大语言模型就是"超大规模的机器学习模型"。理解 ML 基础，你才能看懂：为什么提示词里给例子有效（few-shot 学习）、为什么 Embedding 能算语义相似度、RAG 为什么能减少幻觉。</p>
                        """),
                new Lesson("监督学习：分类与回归", "机器学习基础", 35, "入门", """
                        掌握两大监督任务——分类与回归的原理、常见算法与选型思路，附 scikit-learn 最小示例。""",
                        """
                        <h2>两大任务</h2>
                        <ul>
                        <li><strong>分类（Classification）</strong>：预测离散类别 —— 工单分类（退款/物流/账号）、情绪判断（正/负/中性）；</li>
                        <li><strong>回归（Regression）</strong>：预测连续数值 —— 房价、销售额、回答耗时预估。</li>
                        </ul>
                        <h2>经典算法一览</h2>
                        <ul>
                        <li><strong>逻辑回归</strong>：简单高效的线性分类器，常作基线；</li>
                        <li><strong>决策树 / 随机森林</strong>：可解释性好，表格数据的常青树；</li>
                        <li><strong>梯度提升树（XGBoost/LightGBM）</strong>：表格数据竞赛之王；</li>
                        <li><strong>神经网络</strong>：文本、图像等非结构化数据的主宰。</li>
                        </ul>
                        <h2>最小示例（scikit-learn）</h2>
                        <pre><code>from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.pipeline import make_pipeline

texts = ["退货太麻烦了", "物流三天没动", "账号登不上"]
labels = ["退款", "物流", "账号"]

model = make_pipeline(TfidfVectorizer(), LogisticRegression())
model.fit(texts, labels)              # 训练：数据+答案 → 规则
print(model.predict(["钱怎么退回来"]))  # ['退款']</code></pre>
                        <p>注意思路与 LLM 的对比：监督学习要<strong>标注数据训练</strong>，LLM <strong>零样本</strong>就能分类。但小数据量下，一个轻量分类模型可能更便宜、更稳定、更快 —— 两种手段是互补关系。</p>
                        <h2>选型口诀</h2>
                        <blockquote>表格数据先试梯度提升树；文本/图像用神经网络；样本极少或要求强解释 → 规则 + LLM。</blockquote>
                        """),
                new Lesson("模型评估：过拟合、交叉验证与指标", "机器学习基础", 36, "中级", """
                        看懂准确率、精确率、召回率，理解过拟合的成因与交叉验证，建立正确的模型评估观。""",
                        """
                        <h2>先分对三套数据</h2>
                        <ul>
                        <li><strong>训练集</strong>：模型学习的材料；</li>
                        <li><strong>验证集</strong>：调参时用；</li>
                        <li><strong>测试集</strong>：最终考试，只在最后碰一次。</li>
                        </ul>
                        <h2>过拟合与欠拟合</h2>
                        <ul>
                        <li><strong>过拟合</strong>：训练集 99 分、测试集 60 分 —— 模型把训练数据"背下来"了。药方：更多数据、正则化、简化模型、早停；</li>
                        <li><strong>欠拟合</strong>：训练集也只有 65 分 —— 模型太简单学不动。药方：加特征、换更强的模型。</li>
                        </ul>
                        <h2>分类指标：别只看准确率</h2>
                        <p>欺诈检测里"99% 都不是欺诈"，全猜"不是"准确率也有 99% —— 所以需要：</p>
                        <ul>
                        <li><strong>精确率（Precision）</strong>：报为欺诈的里面，真欺诈占多少（误报成本高就看它）；</li>
                        <li><strong>召回率（Recall）</strong>：真欺诈里面，被抓住了多少（漏报成本高就看它）；</li>
                        <li><strong>F1</strong>：两者的调和平均。</li>
                        </ul>
                        <h2>交叉验证</h2>
                        <pre><code>from sklearn.model_selection import cross_val_score
scores = cross_val_score(model, X, y, cv=5)  # 5 折交叉验证
print(scores.mean(), scores.std())</code></pre>
                        <p>数据少时把数据切 5 份轮流当验证集，评估更稳。<strong>这套评估思想完全适用于 LLM 应用</strong>：本站反复强调的"评测集 + 回归测试"，就是 ML 评估观在 LLM 工程的延续。</p>
                        """),
                new Lesson("神经网络与深度学习入门", "机器学习基础", 37, "中级", """
                        理解神经元、激活函数、反向传播的核心思想，以及为什么深度学习能统治 NLP。""",
                        """
                        <h2>神经元：加权求和 + 激活</h2>
                        <pre><code>输出 = 激活函数( w₁x₁ + w₂x₂ + … + b )</code></pre>
                        <p>单层神经网络只能画直线；<strong>多层 + 非线性激活函数</strong>（ReLU 等）让它能拟合任意复杂函数 —— 这是深度学习能力的根源。</p>
                        <h2>训练怎么发生</h2>
                        <ol>
                        <li><strong>前向传播</strong>：输入经过网络得到预测；</li>
                        <li><strong>损失函数</strong>：量化预测与答案的差距；</li>
                        <li><strong>反向传播</strong>：用链式法则算出每个参数对损失的"责任"（梯度）；</li>
                        <li><strong>梯度下降</strong>：参数朝减小损失的方向挪一小步，重复千万次。</li>
                        </ol>
                        <h2>深度学习的"深度"指什么</h2>
                        <p>指网络层数多。层层堆叠让网络能学到<strong>逐级抽象的特征</strong>：文本任务中，浅层学词法、中层学语法、深层学语义。代价是需要大数据、大算力，且可解释性差。</p>
                        <h2>为什么 NLP 被深度学习统治</h2>
                        <p>文本的特征（语义、上下文）无法人工设计，必须靠端到端学习。从 Word2Vec → RNN → Transformer，表示能力逐代跃迁，最终在 Transformer 上演化出了大语言模型 —— 下一课详解。</p>
                        <blockquote>对 LLM 应用开发者：不需要会训神经网络，但理解"预训练 + 损失 + 梯度"这三个词，能帮你读懂 90% 的大模型技术文章。</blockquote>
                        """),
                new Lesson("NLP 基础：从词向量到 Transformer", "机器学习基础", 38, "中级", """
                        梳理 NLP 表示方法的进化史：One-Hot → 词向量 → RNN → Attention → Transformer，理解大模型的来路。""",
                        """
                        <h2>核心难题：如何让机器理解文字</h2>
                        <p><strong>One-Hot 编码</strong>：每个词一个独热向量。问题是维度爆炸且"猫"和"狗"的距离和"猫"和"火箭"一样远 —— 毫无语义。</p>
                        <h2>词向量（Word Embedding）</h2>
                        <p>Word2Vec/GloVe 把词映射为稠密低维向量，语义相近的词向量相近，甚至存在 <code>国王 - 男 + 女 ≈ 女王</code> 这样的线性关系。<strong>这正是本站 RAG 课程中 Embedding 的思想源头</strong>。</p>
                        <h2>序列建模的挣扎：RNN</h2>
                        <p>词有顺序，RNN 逐词读入并维护"记忆"。但它记不住长文本（长程依赖丢失），且必须逐词串行计算，训练慢。</p>
                        <h2>Attention 与 Transformer（2017）</h2>
                        <p>论文标题就是宣言：《Attention Is All You Need》。核心思想：每个词直接"看"句中所有词，按相关性分配注意力权重，一步到位建立全句关联。</p>
                        <ul>
                        <li><strong>自注意力（Self-Attention）</strong>：并行计算，训练飞快；</li>
                        <li><strong>位置编码</strong>：补上"词序"信息；</li>
                        <li><strong>可堆叠</strong>：层数越多、参数越多，能力越强 —— 为"大"模型铺平道路。</li>
                        </ul>
                        <h2>大模型 = Transformer + 海量数据 + 疯狂堆料</h2>
                        <p>GPT 系列用 Transformer 的解码器堆出千亿参数，把"预测下一个词"做到极致，涌现出了推理、翻译、写代码等通用能力。<strong>理解 Transformer，就理解了 LangChain 里每一个 ChatModel 的内核。</strong></p>
                        """),
                new Lesson("大模型是怎么炼成的：预训练、SFT 与 RLHF", "机器学习基础", 39, "高级", """
                        拆解大语言模型训练三部曲——预训练、指令微调、人类反馈强化学习，理解模型能力与局限的来源。""",
                        """
                        <h2>第一阶段：预训练（Pre-training）</h2>
                        <p>任务朴素到极致：<strong>预测下一个词</strong>。用数万亿 token 的互联网文本训练，模型被迫学会语法、事实、推理 —— 因为猜对下一个词需要这些能力。产出：<strong>基座模型（Base Model）</strong>，会"续写"但不会"对话"。</p>
                        <h2>第二阶段：指令微调（SFT）</h2>
                        <p>用几万~几十万条"指令 → 高质量回答"的样本继续训练，让模型学会<strong>听指令、按对话格式回应</strong>。产出：能用的 Chat 模型。这就是为什么 System Prompt、few-shot 都有效 —— 模型被专门训练过"服从指令上下文"。</p>
                        <h2>第三阶段：RLHF / 对齐</h2>
                        <ol>
                        <li>人类标注员对多个回答排序；</li>
                        <li>用排序数据训练<strong>奖励模型</strong>（学会给回答打分）；</li>
                        <li>用强化学习（PPO/DPO）让模型产出高奖励的回答。</li>
                        </ol>
                        <p>效果：模型变得有帮助、无害、诚实。副作用：<strong>谄媚</strong>（倾向说用户爱听的）和<strong>拒答敏感</strong>。</p>
                        <h2>理解三部曲，看懂应用层现象</h2>
                        <ul>
                        <li>模型知识过时 → 预训练数据有截止日期 → 所以要 <strong>RAG</strong>；</li>
                        <li>模型幻觉 → 它本质是"概率续写器"，不是数据库 → 所以要<strong>引用溯源 + 忠实度约束</strong>；</li>
                        <li>输出不稳定 → temperature 影响采样分布 → 抽取类任务设为 0；</li>
                        <li>想让它学私有知识 → SFT 成本高易遗忘 → 优先考虑 RAG 而非微调。</li>
                        </ul>
                        <blockquote>预训练给能力，SFT 给格式，RLHF 给性格。LLM 应用开发的全部技巧，都建立在理解这三句话之上。</blockquote>
                        """),
                new Lesson("Embedding 深入：语义检索的数学原理", "机器学习基础", 40, "高级", """
                        深入 Embedding 的训练原理与相似度度量，理解余弦相似度、对比学习，打通 RAG 的底层逻辑。""",
                        """
                        <h2>Embedding 是怎么训出来的</h2>
                        <p>现代文本 Embedding 模型用<strong>对比学习（Contrastive Learning）</strong>训练：</p>
                        <ul>
                        <li>正样本对：问句和它的正确答案（语义相关）→ 拉近向量；</li>
                        <li>负样本对：随机不相关文本 → 推远向量。</li>
                        </ul>
                        <p>训练目标就是让"语义相近的文本在向量空间中彼此靠近"。这解释了 RAG 检索的一切行为：为什么换嵌入模型会改变召回、为什么领域术语检索不准（训练数据里没见过）。</p>
                        <h2>相似度怎么算</h2>
                        <pre><code>余弦相似度 = cos(θ) = A·B / (|A| × |B|)</code></pre>
                        <ul>
                        <li>只比方向不比长度，1 = 完全同向，0 = 无关；</li>
                        <li>多数向量库默认用它；点积（内积）在归一化向量上等价；</li>
                        <li>欧氏距离在高维文本向量上效果通常也接近。</li>
                        </ul>
                        <h2>维度与归一化</h2>
                        <ul>
                        <li>常见维度：384（MiniLM）、1536（OpenAI）、1024/2048（国产模型）；维度高表达力强但存储与计算贵；</li>
                        <li><strong>归一化</strong>：很多模型输出已归一化，混用时注意是否需要重归一化，否则相似度会失真。</li>
                        </ul>
                        <h2>实战要点回连</h2>
                        <ul>
                        <li>查询和文档要用<strong>同一个</strong>嵌入模型（空间不同无法比较）；</li>
                        <li>检索不准先怀疑：切分破坏语义、领域词没见过，其次才是换模型；</li>
                        <li>评测嵌入模型质量：用"问题→正确文档"对算 Hit Rate（见 RAG 评估课）。</li>
                        </ul>
                        <blockquote>Embedding 是连接"机器学习"与"LLM 应用"最紧密的一座桥 —— 本站 RAG 全套课程的地基就在这里。</blockquote>
                        """),
                new Lesson("微调 vs RAG vs 提示工程：如何选择", "机器学习基础", 41, "中级", """
                        面对私有知识或特定行为需求，系统对比三种技术路线的成本、效果与适用场景，给出决策框架。""",
                        """
                        <h2>三种路线一句话</h2>
                        <ul>
                        <li><strong>提示工程（Prompt Engineering）</strong>：不改模型，只在输入上下功夫。几分钟见效，零训练成本；</li>
                        <li><strong>RAG</strong>：不改模型，把知识放进检索库，回答时注入。知识可随时更新、可溯源；</li>
                        <li><strong>微调（Fine-tuning）</strong>：用私有数据继续训练模型，改变模型本身的行为、格式与风格。</li>
                        </ul>
                        <h2>决策框架：先问两个问题</h2>
                        <p><strong>问题一：模型缺的是"知识"还是"行为"？</strong></p>
                        <ul>
                        <li>知识（产品手册、实时数据、私有文档）→ <strong>RAG</strong>；</li>
                        <li>行为（固定输出格式、特定语气、领域任务模式）→ 先提示工程，不够再<strong>微调</strong>。</li>
                        </ul>
                        <p><strong>问题二：知识/行为多久变一次？</strong></p>
                        <ul>
                        <li>天天变 → 只能 RAG（微调追不上）；</li>
                        <li>季度级稳定 → 微调才值得考虑。</li>
                        </ul>
                        <h2>成本对比</h2>
                        <table>
                        <tr><th></th><th>提示工程</th><th>RAG</th><th>微调</th></tr>
                        <tr><td>启动成本</td><td>小时级</td><td>天级</td><td>周级+GPU</td></tr>
                        <tr><td>更新知识</td><td>改提示词</td><td>更新向量库</td><td>重新训练</td></tr>
                        <tr><td>可溯源</td><td>弱</td><td>强（引用）</td><td>弱</td></tr>
                        <tr><td>降低幻觉</td><td>有限</td><td>显著</td><td>不一定</td></tr>
                        </table>
                        <h2>组合拳才是常态</h2>
                        <p>生产级应用往往三者叠加：微调打底（稳定格式与风格）+ RAG 供知识（实时、可溯源）+ 提示工程调细节（每次迭代只需改 prompt）。<strong>顺序永远是：提示工程 → RAG → 微调，能用便宜的就不上贵的。</strong></p>
                        """)
        );
    }
}
