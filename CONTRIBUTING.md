# 贡献指南

感谢你愿意改进本项目。

## 开发环境

1. 安装 JDK 17+ 与 Maven
2. Fork / 克隆仓库
3. 复制本地配置（可选，用于 AI 聊天）：

```bash
cp src/main/resources/application-local.yml.example src/main/resources/application-local.yml
```

4. 启动：`mvn spring-boot:run`
5. 提交前建议本地执行：`mvn -B verify`

## 分支与提交

- 从最新的默认分支创建功能分支（如 `feat/xxx`、`fix/xxx`、`docs/xxx`）
- 提交信息请简明说明「为什么改」，中英文均可
- 不要提交：`*.db`、`*.log`、`application-local.yml`、真实 API Key、本机绝对路径

## Pull Request

1. 描述改动目的与验证方式（如何本地复现/验证）
2. 保持改动聚焦；避免无关格式化大扫荡
3. 代码注释请使用中文（与仓库约定一致）
4. 除非议题明确要求，否则不要主动新增测试代码以外的大范围测试脚手架

## 行为准则

请保持友善、建设性讨论。恶意、骚扰或违法内容的贡献将被拒绝。

## 安全相关改动

涉及沙箱隔离、鉴权、密钥处理的改动，请在 PR 中单独说明风险与测试情况；漏洞报告请遵循 [SECURITY.md](SECURITY.md)。
