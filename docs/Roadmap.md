# 开发路线图
## AI学习监督安卓APP

---

## 阶段总览

```
M1 ──→ M2 ──→ M3 ──→ M4 ──→ M5
基础框架  核心功能  悬浮窗   数据分析  上线准备
(2周)   (3周)   (2周)   (2周)   (1周)
```

---

## M1 - 基础框架搭建（第 1-2 周）

### 目标
搭建可运行的 Android 项目骨架，完成基础 UI 框架和导航。

### 任务清单

| # | 任务 | 产出 | 优先级 |
|---|------|------|--------|
| 1.1 | 迁移到 Jetpack Compose + Material3 | build.gradle.kts 更新 | P0 |
| 1.2 | 配置 Hilt 依赖注入 | Application + Module | P0 |
| 1.3 | 搭建 Navigation Compose 导航 | NavGraph + 底部导航栏 | P0 |
| 1.4 | 定义 Theme（颜色/字体/形状） | Theme.kt | P0 |
| 1.5 | 创建首页框架 | HomeScreen | P0 |
| 1.6 | Room 数据库初始化 | Database + Entity | P1 |
| 1.7 | 通用 UI 组件库 | LoadingDialog, ErrorView 等 | P1 |

### 交付标准
- [ ] APP 可编译运行
- [ ] 底部导航切换 4 个 Tab
- [ ] Hilt DI 正常工作
- [ ] Room 数据库可读写

---

## M2 - 核心功能开发（第 3-5 周）

### 目标
实现拍照识题 → AI 诊断 → 错题记录的核心链路。

### 任务清单

| # | 任务 | 产出 | 优先级 |
|---|------|------|--------|
| 2.1 | CameraX 拍照模块 | ScanScreen + CameraPreview | P0 |
| 2.2 | 相册图片选择 | PhotoPicker | P0 |
| 2.3 | ML Kit OCR 集成 | TextRecognitionManager | P0 |
| 2.4 | AI API 接入（OpenAI/私有） | AiDiagnosisService | P0 |
| 2.5 | 诊断结果展示 | DiagnosisScreen | P0 |
| 2.6 | 错题保存到 Room | MistakeRepository | P0 |
| 2.7 | 错题本列表 | MistakesScreen + 搜索/筛选 | P0 |
| 2.8 | 错题详情页 | MistakeDetailScreen | P1 |
| 2.9 | 知识点标签管理 | TagChip + 筛选 | P1 |

### 交付标准
- [ ] 拍照后 OCR 识别题目文本
- [ ] AI 返回错因分析并展示
- [ ] 错题自动保存到本地数据库
- [ ] 错题本可按科目/时间筛选

---

## M3 - 悬浮窗与全局功能（第 6-7 周）

### 目标
实现悬浮窗入口，支持在任意 APP 上使用识题功能。

### 任务清单

| # | 任务 | 产出 | 优先级 |
|---|------|------|--------|
| 3.1 | FloatingWindowService | 悬浮窗 Service | P0 |
| 3.2 | 悬浮窗权限引导 | 权限申请页面 | P0 |
| 3.3 | 悬浮窗 UI（收起/展开） | Compose 悬浮窗 | P0 |
| 3.4 | 截屏识题 | MediaProjection 截屏 | P0 |
| 3.5 | 前台服务通知 | Notification Channel | P1 |
| 3.6 | 悬浮窗拖动与吸附 | 手势处理 | P1 |

### 交付标准
- [ ] 悬浮窗可在任意 APP 上显示
- [ ] 点击悬浮窗触发截屏/拍照
- [ ] 识别结果在悬浮窗内展示
- [ ] 权限申请流程完整

---

## M4 - 数据分析与可视化（第 8-9 周）

### 目标
实现学情统计、知识图谱和复习提醒。

### 任务清单

| # | 任务 | 产出 | 优先级 |
|---|------|------|--------|
| 4.1 | 学情统计 Repository | StatsRepository | P0 |
| 4.2 | 正确率趋势图表 | LineChart Composable | P0 |
| 4.3 | 科目/知识点掌握度 | RadarChart / BarChart | P0 |
| 4.4 | 艾宾浩斯复习提醒 | ReviewScheduler + WorkManager | P1 |
| 4.5 | 知识图谱可视化 | KnowledgeGraph Composable | P1 |
| 4.6 | 学习时长统计 | SessionTracker | P2 |

### 交付标准
- [ ] 学情分析页面展示正确率趋势
- [ ] 知识点掌握度可视化
- [ ] 复习提醒正常推送

---

## M5 - 上线准备（第 10 周）

### 目标
全面测试、性能优化、发布准备。

### 任务清单

| # | 任务 | 产出 | 优先级 |
|---|------|------|--------|
| 5.1 | 单元测试补充 | 覆盖率 > 60% | P0 |
| 5.2 | UI 测试 | 关键路径覆盖 | P0 |
| 5.3 | 性能优化 | 启动时间、内存 | P0 |
| 5.4 | 签名与混淆配置 | ProGuard rules | P0 |
| 5.5 | 应用图标与启动页 | SplashScreen | P1 |
| 5.6 | 隐私政策与用户协议 | 文档 + 页面 | P1 |

### 交付标准
- [ ] 所有 P0 功能测试通过
- [ ] APK < 30MB
- [ ] 无 ANR / Crash
- [ ] 隐私合规

---

## 技术债务管理

每个迭代结束时预留 **1 天** 处理技术债务：
- 代码重构
- 依赖更新
- 文档同步
- Bug 修复
