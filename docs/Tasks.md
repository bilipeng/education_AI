# 任务拆解
## AI学习监督安卓APP

---

## 当前阶段：M1 - 基础框架搭建

### Sprint 1（第 1 周）

#### T-1.1 迁移到 Jetpack Compose + Material3
- **状态**: TODO
- **描述**: 将项目从 View 系统迁移到 Jetpack Compose
- **子任务**:
  - [ ] 更新 build.gradle.kts，添加 Compose 依赖
  - [ ] 添加 Compose BOM、Material3、Navigation
  - [ ] 配置 kotlin-compose 插件
  - [ ] 创建 Theme.kt（Color、Type、Shape）
  - [ ] 验证 Compose Hello World 可运行
- **验收**: APP 启动显示 Compose 界面
- **预估**: 1d

#### T-1.2 配置 Hilt 依赖注入
- **状态**: TODO
- **描述**: 集成 Hilt，建立 DI 基础
- **子任务**:
  - [ ] 添加 Hilt + KSP 插件和依赖
  - [ ] 创建 EducationAIApp.kt + @HiltAndroidApp
  - [ ] 创建 MainActivity.kt + @AndroidEntryPoint
  - [ ] 创建 DatabaseModule（提供 Room 实例）
  - [ ] 创建 RepositoryModule（绑定接口）
- **验收**: Hilt 注入成功，无编译错误
- **预估**: 0.5d

#### T-1.3 搭建 Navigation Compose 导航
- **状态**: TODO
- **描述**: 实现底部导航 + 页面路由
- **子任务**:
  - [ ] 定义 Screen sealed class（路由枚举）
  - [ ] 创建 AppNavGraph.kt
  - [ ] 实现底部导航栏（首页/扫描/错题本/我的）
  - [ ] 各页面创建占位 Screen
- **验收**: 底部导航切换正常，页面路由工作
- **预估**: 1d

#### T-1.4 定义 Theme
- **状态**: TODO
- **描述**: 建立应用主题系统
- **子任务**:
  - [ ] Color.kt - 主题色板（Light/Dark）
  - [ ] Type.kt - 字体规范
  - [ ] Theme.kt - MaterialTheme 封装
- **验收**: 主题在 Light/Dark 模式下正常显示
- **预估**: 0.5d

### Sprint 2（第 2 周）

#### T-1.5 创建首页框架
- **状态**: TODO
- **描述**: 首页 UI，展示快捷入口和学习概览
- **子任务**:
  - [ ] HomeScreen.kt - 顶部问候 + 今日统计
  - [ ] QuickActions - 拍照识题/错题本/学情分析入口
  - [ ] RecentActivity - 最近学习记录
- **验收**: 首页展示完整，点击入口可跳转
- **预估**: 1d

#### T-1.6 Room 数据库初始化
- **状态**: TODO
- **描述**: 定义数据库表结构，初始化 Room
- **子任务**:
  - [ ] 定义 MistakeEntity
  - [ ] 定义 StudySessionEntity
  - [ ] 定义 KnowledgePointEntity
  - [ ] 创建 MistakeDao
  - [ ] 创建 EducationDatabase
  - [ ] DatabaseModule 提供实例
- **验收**: 数据库可增删改查
- **预估**: 1d

#### T-1.7 通用 UI 组件库
- **状态**: TODO
- **描述**: 创建复用的 Compose 组件
- **子任务**:
  - [ ] LoadingDialog - 加载弹窗
  - [ ] ErrorView - 错误展示
  - [ ] EmptyView - 空状态
  - [ ] TagChip - 标签组件
  - [ ] StatCard - 统计卡片
- **验收**: 组件可在各页面复用
- **预估**: 1d

---

## 后续阶段任务（概要）

### M2 - 核心功能（第 3-5 周）

| 任务 ID | 任务 | 预估 | 前置 |
|---------|------|------|------|
| T-2.1 | CameraX 拍照模块 | 2d | T-1.3 |
| T-2.2 | 相册图片选择 | 1d | T-1.3 |
| T-2.3 | ML Kit OCR 集成 | 2d | T-2.1 |
| T-2.4 | AI API 接入 | 2d | T-1.6 |
| T-2.5 | 诊断结果展示 | 1d | T-2.4 |
| T-2.6 | 错题保存 | 1d | T-2.4, T-1.6 |
| T-2.7 | 错题本列表 | 2d | T-2.6 |
| T-2.8 | 错题详情页 | 1d | T-2.7 |
| T-2.9 | 知识点标签管理 | 1d | T-2.7 |

### M3 - 悬浮窗（第 6-7 周）

| 任务 ID | 任务 | 预估 | 前置 |
|---------|------|------|------|
| T-3.1 | FloatingWindowService | 2d | T-2.3 |
| T-3.2 | 悬浮窗权限引导 | 1d | T-3.1 |
| T-3.3 | 悬浮窗 UI | 2d | T-3.1 |
| T-3.4 | 截屏识题 | 2d | T-3.1, T-2.3 |
| T-3.5 | 前台服务通知 | 0.5d | T-3.1 |
| T-3.6 | 悬浮窗拖动吸附 | 1d | T-3.3 |

### M4 - 数据分析（第 8-9 周）

| 任务 ID | 任务 | 预估 | 前置 |
|---------|------|------|------|
| T-4.1 | StatsRepository | 1d | T-2.6 |
| T-4.2 | 正确率趋势图表 | 2d | T-4.1 |
| T-4.3 | 知识点掌握度图表 | 2d | T-4.1 |
| T-4.4 | 艾宾浩斯复习提醒 | 2d | T-2.6 |
| T-4.5 | 知识图谱可视化 | 3d | T-4.1 |

---

## 任务状态说明

| 状态 | 含义 |
|------|------|
| TODO | 未开始 |
| IN_PROGRESS | 进行中 |
| IN_REVIEW | 待审核 |
| DONE | 已完成 |
| BLOCKED | 被阻塞 |
