package top.mengbaihe.langchainlearning.config;

import top.mengbaihe.langchainlearning.entity.Lesson;

import java.util.List;

/**
 * 第十批知识库种子内容：4 篇 MoE 混合专家课程（orderIndex 74-77）。
 */
final class SeedLessonsMoE {

    private SeedLessonsMoE() {
    }

    static List<Lesson> all() {
        return List.of(
                new Lesson("MoE 混合专家：用稀疏激活突破参数瓶颈", "MoE 混合专家", 74, "中级", """
                        理解 Mixture of Experts 的核心思想：门控按需激活部分专家，把"模型总参数量"与"单次计算量"解耦。""",
                        """
                        <h2>稠密模型的困境</h2>
                        <p>传统 Transformer（如 GPT、LLaMA）是<strong>稠密模型</strong>：每个 token 都要经过<strong>全部</strong>参数。想变强只能堆参数，但计算成本与参数量同步暴涨 —— 671B 的稠密模型没人跑得起。</p>
                        <h2>MoE 的解法：分科问诊</h2>
                        <p><strong>混合专家（Mixture of Experts）</strong>把 FFN 层替换成多个并行的"专家 FFN"，外加一个<strong>门控网络（Router/Gating）</strong>：每个 token 只被路由给<strong>少数最合适的专家</strong>（如 256 个专家选 8 个）。</p>
                        <pre><code>             ┌─ 专家 1 (FFN) ─┐
token ─→ 门控 ─┼─ 专家 2 (FFN) ─┼→ 加权合并 → 输出
             └─ 专家 N (FFN) ─┘
      （只有得分 Top-K 的专家实际计算）</code></pre>
                        <h2>关键概念：总参数 ≠ 计算参数</h2>
                        <ul>
                        <li><strong>总参数量</strong>：所有专家加起来，决定模型的能力上限与显存占用；</li>
                        <li><strong>激活参数量</strong>：每个 token 实际用到的部分，决定单次推理的计算量与速度。</li>
                        </ul>
                        <p>例：DeepSeek-V3 总参数 671B，但每 token 仅激活约 <strong>37B</strong> —— 获得超大模型的能力，付出中型模型的推理成本。这就是 MoE 火爆的原因。</p>
                        <h2>用你熟悉的话理解</h2>
                        <blockquote>MoE 之于 Transformer，就像本站《意图识别》路由之于助手：不把问题丢给所有人，而是先判断"该谁处理"。区别在于 MoE 的路由在每一层、每个 token 上都发生一次。</blockquote>
                        <h2>代表模型</h2>
                        <ul>
                        <li>Mixtral 8x7B（开源 MoE 出圈之作，8 专家选 2）；</li>
                        <li>DeepSeek-V3/R1、Qwen3-MoE、GLM 系列大杯（国产旗舰普遍采用 MoE）；</li>
                        <li>GPT-4 被广泛推测也采用 MoE 架构（未官方证实）。</li>
                        </ul>
                        """),
                new Lesson("MoE 架构细节：门控路由与负载均衡", "MoE 混合专家", 75, "高级", """
                    深入 MoE 的三个关键技术点：Top-K 门控路由、负载均衡损失，以及共享专家等架构改良。""",
                    """
                        <h2>门控路由：每个 token 一次"分诊"</h2>
                        <pre><code># Router：一个小的线性层 + Top-K 选择
logits = W_g @ token_hidden          # 对每个专家打分
probs = softmax(top_k(logits, K))    # 只保留得分最高的 K 个
output = Σ probs_i × Expert_i(token) # 加权合并</code></pre>
                        <ul>
                        <li><strong>Top-K 路由</strong>：Mixtral 取 K=2，DeepSeek-V3 每 token 路由到 8 个专家（细粒度专家 + 分组路由）；</li>
                        <li>路由是<strong>离散选择</strong>（不可导），靠"得分加权"让梯度仍能流入门控 —— 训练能收敛的关键设计。</li>
                        </ul>
                        <h2>负载均衡：防止"能者多劳"的塌缩</h2>
                        <p>如果没有约束，路由会自我强化：少数"明星专家"越练越强、被分到更多 token，其他专家荒废 —— 模型实际可用容量骤降。对策：</p>
                        <ul>
                        <li><strong>负载均衡辅助损失</strong>：训练时惩罚专家间负载不均（Switch Transformer 首创）；</li>
                        <li><strong>专家容量限制</strong>：每个专家每批次只处理固定数量 token，超出的"溢出"（drop 或绕过）；</li>
                        <li><strong>无辅助损失路由</strong>：DeepSeek-V3 的创新，用动态偏置调节而非额外损失项，均衡效果更稳。</li>
                        </ul>
                        <h2>架构改良趋势</h2>
                        <ul>
                        <li><strong>细粒度专家</strong>：专家更多更小（DeepSeek-V3：256 个），组合更灵活、能力更细；</li>
                        <li><strong>共享专家（Shared Expert）</strong>：少数专家每个 token 必经，负责通用知识，其余专家按需路由 —— 减少专家间冗余；</li>
                        <li><strong>分组路由</strong>：先选专家组再选专家，兼顾负载与通信效率。</li>
                        </ul>
                        <blockquote>记忆锚点：Router≈意图识别，专家≈工具集，负载均衡≈"不能让一个同事干所有活"的管理学。</blockquote>
                        """),
                new Lesson("MoE 的训练与推理：显存换算力的经济学", "MoE 混合专家", 76, "高级", """
                    MoE 推理快在哪、贵在哪：激活参数决定 FLOPs，总参数决定显存；训练侧的不稳定与并行策略。""",
                    """
                        <h2>推理经济学的核心公式</h2>
                        <ul>
                        <li><strong>计算量（FLOPs）∝ 激活参数量</strong>：每 token 只过 Top-K 专家，速度快、电费省；</li>
                        <li><strong>显存占用 ∝ 总参数量</strong>：所有专家都得常驻显存待命。</li>
                        </ul>
                        <p>结论：MoE 是<strong>"用显存换算力"</strong>的架构。DeepSeek-V3 要 671B 全量装进显存（量化后仍需数百 GB），但吞吐接近 37B 稠密模型。因此 API 便宜 ≠ 本地白嫖：本地部署 MoE 对显存要求反而高于同能力稠密模型。</p>
                        <h2>推理侧的其他特点</h2>
                        <ul>
                        <li><strong>显存带宽常是瓶颈</strong>：每 token 都要从显存读专家权重，批量越大越能摊薄；</li>
                        <li><strong>批处理友好度下降</strong>：不同 token 路由到不同专家，专家权重的访问模式分散；</li>
                        <li><strong>KV Cache 与 MoE 无关</strong>：注意力部分与稠密模型相同 —— 这也是为什么"上下文窗口"话题对两者一致。</li>
                        </ul>
                        <h2>训练侧的挑战</h2>
                        <ul>
                        <li><strong>路由不稳定</strong>：早期训练路由抖动剧烈，负载均衡损失系数要仔细调；</li>
                        <li><strong>专家并行（EP）</strong>：专家分布在不同 GPU 上，token 需要 all-to-all 通信 —— 大规模 MoE 训练的网络开销主要来源；</li>
                        <li><strong>微调门槛</strong>：MoE 模型全量微调成本高，LoRA 通常只挂在注意力层或共享专家上。</li>
                        </ul>
                        <h2>对应用开发者的实际影响</h2>
                        <ul>
                        <li>API 选型：MoE 旗舰（DeepSeek-V3、GLM 大杯）通常<strong>单价更低、速度更快</strong>，能力还强 —— 应用层直接受益；</li>
                        <li>本地部署：量力而行，先看<strong>激活参数</strong>对应的推理速度，再看总参数对应的显存需求；</li>
                        <li>延迟敏感场景：MoE 的"每 token 路由"开销极小（一个线性层），不构成瓶颈。</li>
                        </ul>
                        """),
                new Lesson("主流 MoE 模型盘点与选型指南", "MoE 混合专家", 77, "中级", """
                    纵览 Mixtral、DeepSeek、Qwen、GLM 等主流 MoE 模型的设计差异，学会用"总参数/激活参数/专家数"三要素读懂模型卡片。""",
                    """
                        <h2>读懂 MoE 模型卡片的三个数字</h2>
                        <ul>
                        <li><strong>总参数量</strong>：能力上限的参考（越大通常越强）；</li>
                        <li><strong>激活参数量</strong>：决定推理速度与 API 成本；</li>
                        <li><strong>专家数 / Top-K</strong>：路由粒度（如 Mixtral 8 选 2，DeepSeek-V3 256 细粒度专家选 8）。</li>
                        </ul>
                        <h2>代表性模型速览</h2>
                        <ul>
                        <li><strong>Mixtral 8x7B</strong>：开源 MoE 普及者；8 专家选 2，总 ~47B / 激活 ~13B —— MoE 经济学的教科书案例；</li>
                        <li><strong>DeepSeek-V3 / R1</strong>：671B 总参 / ~37B 激活，细粒度专家 + 共享专家 + 无辅助损失路由，开源 MoE 的高峰；R1 系列叠加推理强化；</li>
                        <li><strong>Qwen3-MoE 系列</strong>：阿里开源 MoE，多尺寸覆盖，生态工具链完善；</li>
                        <li><strong>GLM 系列</strong>：智谱旗舰普遍采用 MoE 路线（如 GLM-4.5 等），中文能力强、API 价格友好；</li>
                        <li><strong>Switch Transformer</strong>：学术里程碑（Top-1 路由 + 万亿参数实验），理解 MoE 原理的最佳起点。</li>
                        </ul>
                        <h2>选型三问</h2>
                        <ol>
                        <li><strong>部署在哪？</strong>本地小显存 → 激活参数小、总量适中的型号或稠密小模型；云端 API → MoE 旗舰通常性价比最优；</li>
                        <li><strong>在意什么？</strong>吞吐/成本看激活参数；能力上限看总参数与训练数据；</li>
                        <li><strong>任务类型？</strong>多领域混杂任务 MoE 受益明显（不同专家擅长不同域）；窄域任务稠密小模型可能足够。</li>
                        </ol>
                        <h2>与站内知识的连接</h2>
                        <ul>
                        <li>MoE 的路由思想 ↔《意图识别》《OpenClaw 工具路由》：都是"先分诊，再处理"；</li>
                        <li>MoE 的稀疏激活 ↔ 稠密模型的推理成本：呼应《Tokens、上下文窗口与成本》与《推理加速》课。</li>
                        </ul>
                        <blockquote>一句话总结：MoE 把"更多参数"和"更多计算"解绑了——这是 2024 年以来开源模型追平闭源的最大功臣。</blockquote>
                        """)
        );
    }
}
