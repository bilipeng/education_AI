# CLAUDE.md - AI学习监督安卓APP

## 项目概述
基于 Android + Kotlin + Jetpack Compose 的 AI 学习监督应用。通过 OCR 识别题目、AI 诊断错因、错题追踪，实现学习过程中的实时监督。

## 技术栈
- 语言：Kotlin
- UI：Jetpack Compose + Material3
- 架构：MVVM + Clean Architecture
- DI：Hilt
- 数据库：Room
- 网络：Retrofit + OkHttp
- OCR：ML Kit
- 最低 SDK：API 26 (Android 8.0)

## 项目结构
```
docs/          → 项目文档（PRD, Architecture, Roadmap, Tasks, QA）
prompts/       → Agent 提示词与工作流
app/           → Android 主模块
```

## 开发工作流
参见 `prompts/workflow.md`

```
产品需求 → 技术架构 → 模块拆解 → 编码实现 → QA 验证 → 交付
```

## Stop Rules（停止规则）
**参见 `prompts/stop_rules.md`**

每次任务结束前必须确认：
1. 需求是否完成
2. 是否可编译运行
3. 是否无错误（编译 0 error，测试全通过）
4. 文档是否已更新
5. 是否通过自测/QA

**未完成不得停止。**

## Agent 角色
| Agent | 文件 | 职责 |
|-------|------|------|
| 产品经理 | `prompts/product_agent.md` | 需求管理、优先级、用户故事 |
| 架构师 | `prompts/architect_agent.md` | 技术选型、架构设计、代码审查 |
| 工程师 | `prompts/engineer_agent.md` | 编码实现、单元测试、自测 |
| QA | `prompts/qa_agent.md` | 测试用例、Bug 管理、质量把关 |

## 常用命令
```bash
./gradlew assembleDebug          # 编译
./gradlew testDebugUnitTest      # 单元测试
./gradlew lintDebug              # Lint 检查
./gradlew connectedDebugAndroidTest  # 仪器测试
```

## 文档索引
- `docs/PRD.md` - 产品需求文档
- `docs/Architecture.md` - 技术架构文档
- `docs/Roadmap.md` - 开发路线图
- `docs/Tasks.md` - 任务拆解
- `docs/QA.md` - 测试验收标准
