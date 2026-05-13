# 测试验收标准
## AI学习监督安卓APP

---

## 1. 测试策略

### 1.1 测试金字塔

```
         ┌──────────┐
         │  E2E 测试  │  少量关键路径
        ┌┴──────────┴┐
        │  UI 测试     │  Compose 测试
       ┌┴────────────┴┐
       │  集成测试      │  Repository + DB
      ┌┴──────────────┴┐
      │   单元测试       │  ViewModel, UseCase, Utils
      └────────────────┘
```

### 1.2 测试覆盖率目标

| 层级 | 目标覆盖率 |
|------|-----------|
| Domain（UseCase） | ≥ 80% |
| ViewModel | ≥ 70% |
| Repository | ≥ 60% |
| UI（关键路径） | 100% 覆盖 |

---

## 2. 各阶段验收标准

### 2.1 M1 验收清单

| 检查项 | 标准 | 测试方法 |
|--------|------|---------|
| 编译 | 零错误零警告 | `./gradlew assembleDebug` |
| 启动 | 冷启动 < 2s | 手动计时 |
| 导航 | 4 个 Tab 切换正常 | UI 测试 |
| DI | Hilt 注入无异常 | 启动无 Crash |
| 数据库 | CRUD 操作正常 | 单元测试 |
| 主题 | Light/Dark 正确显示 | 截图对比 |

### 2.2 M2 验收清单

| 检查项 | 标准 | 测试方法 |
|--------|------|---------|
| 拍照 | 成功获取图片 | 真机测试 |
| OCR | 识别准确率 ≥ 90% | 100 题样本测试 |
| AI 诊断 | 响应 < 5s | 计时测试 |
| 错题保存 | 数据持久化 | 断电重启验证 |
| 错题筛选 | 按科目/时间正确筛选 | UI 测试 |

### 2.3 M3 验收清单

| 检查项 | 标准 | 测试方法 |
|--------|------|---------|
| 悬浮窗权限 | 引导流程完整 | 无权限状态测试 |
| 悬浮窗显示 | 不遮挡输入区域 | 多 APP 测试 |
| 截屏识题 | 截屏 + OCR 链路通 | 真机测试 |
| 服务保活 | 后台 30 分钟不被杀 | 长时间测试 |

### 2.4 M4 验收清单

| 检查项 | 标准 | 测试方法 |
|--------|------|---------|
| 图表渲染 | 数据正确，动画流畅 | 视觉检查 |
| 统计准确性 | 数据与实际一致 | 人工核对 |
| 复习提醒 | 准时推送 | 闹钟测试 |

---

## 3. 单元测试规范

### 3.1 测试文件命名

```
// 源文件
app/src/main/java/.../MistakeRepository.kt

// 测试文件
app/src/test/java/.../MistakeRepositoryTest.kt
```

### 3.2 测试模板

```kotlin
@HiltAndroidTest
@UninstallModules(DatabaseModule::class)
class MistakeRepositoryTest {

    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var repository: MistakeRepository

    @Before
    fun setup() {
        hiltRule.inject()
    }

    @Test
    fun `addMistake should persist to database`() = runTest {
        // Given
        val mistake = createTestMistake()

        // When
        repository.addMistake(mistake)

        // Then
        val result = repository.getMistakeById(mistake.id).first()
        assertThat(result).isNotNull()
        assertThat(result.questionText).isEqualTo(mistake.questionText)
    }
}
```

### 3.3 关键测试场景

| 模块 | 测试场景 |
|------|---------|
| MistakeRepository | 增删改查、筛选、排序 |
| AiDiagnosisService | 成功响应、超时、解析错误 |
| TextRecognitionManager | 正确识别、模糊图片、空图片 |
| ReviewScheduler | 复习时间计算、提醒触发 |
| HomeViewModel | 状态更新、错误处理 |

---

## 4. UI 测试规范

### 4.1 Compose 测试

```kotlin
@HiltAndroidTest
class HomeScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeScreen_displaysQuickActions() {
        composeRule.apply {
            onNodeWithText("拍照识题").assertIsDisplayed()
            onNodeWithText("错题本").assertIsDisplayed()
            onNodeWithText("学情分析").assertIsDisplayed()
        }
    }

    @Test
    fun homeScreen_clickScan_navigatesToScan() {
        composeRule.apply {
            onNodeWithText("拍照识题").performClick()
            onNodeWithTag("scan_screen").assertIsDisplayed()
        }
    }
}
```

### 4.2 关键路径覆盖

| 路径 | 测试用例 |
|------|---------|
| 首页 → 拍照 → OCR → 诊断 → 保存 | 全链路 E2E |
| 错题本 → 筛选 → 详情 → 删除 | CRUD 流程 |
| 设置 → 权限管理 | 权限引导 |
| 悬浮窗 → 截屏 → 识别 | 核心功能 |

---

## 5. 性能测试

| 指标 | 目标 | 测试工具 |
|------|------|---------|
| 冷启动 | < 2s | `adb shell am start` |
| 帧率 | ≥ 55fps | GPU Profiler |
| 内存 | < 150MB | Android Profiler |
| APK 大小 | < 30MB | `./gradlew assembleRelease` |
| OCR 识别 | < 3s | 计时 |
| AI 响应 | < 5s | 计时 |

---

## 6. 兼容性测试

| 维度 | 范围 |
|------|------|
| Android 版本 | 8.0 (API 26) ~ 15 (API 36) |
| 屏幕尺寸 | 小屏(5") / 中屏(6") / 大屏(7"+) |
| 分辨率 | 720p / 1080p / 1440p |
| 厂商 | 三星、华为、小米、OPPO、vivo |

---

## 7. Bug 分级

| 等级 | 定义 | 响应时间 |
|------|------|---------|
| P0 - 致命 | Crash、数据丢失、无法启动 | 立即修复 |
| P1 - 严重 | 核心功能不可用 | 24h 内修复 |
| P2 - 一般 | 功能异常但有绕过方案 | 下个迭代修复 |
| P3 - 轻微 | UI 畸形、文案错误 | 排期修复 |

---

## 8. 发布检查清单

- [ ] 所有 P0/P1 Bug 已修复
- [ ] 单元测试通过率 100%
- [ ] 关键路径 UI 测试通过
- [ ] ProGuard 混淆配置正确
- [ ] 签名配置正确
- [ ] 版本号已更新
- [ ] 隐私政策已更新
- [ ] 应用图标和启动页就绪
