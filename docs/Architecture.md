# 技术架构文档
## AI学习监督安卓APP

---

## 1. 架构总览

```
┌─────────────────────────────────────────────┐
│                  UI Layer                    │
│         Jetpack Compose + Material3          │
├─────────────────────────────────────────────┤
│               ViewModel Layer                │
│           StateFlow + UseCases               │
├─────────────────────────────────────────────┤
│                Domain Layer                  │
│         Repository Interfaces + Models       │
├─────────────────────────────────────────────┤
│                 Data Layer                   │
│    Room DB │ Retrofit API │ CameraX │ OCR    │
├─────────────────────────────────────────────┤
│              Platform Services               │
│  FloatingWindow │ Notification │ WorkManager │
└─────────────────────────────────────────────┘
```

---

## 2. 模块划分

### 2.1 模块结构

```
education_AI/
├── app/                          # 主模块（入口 + DI）
├── core/                         # 公共基础库
│   ├── core-ui/                  # 通用 Compose 组件
│   ├── core-data/                # 数据层实现
│   ├── core-database/            # Room 数据库
│   ├── core-network/             # 网络层
│   └── core-common/              # 工具类、扩展函数
├── feature/                      # 功能模块
│   ├── feature-scan/             # 拍照识题
│   ├── feature-diagnosis/        # AI 诊断
│   ├── feature-mistakes/         # 错题本
│   ├── feature-analysis/         # 学情分析
│   ├── feature-floating/         # 悬浮窗
│   └── feature-settings/         # 设置
└── docs/                         # 项目文档
```

### 2.2 模块依赖关系

```
app → feature-* → core-ui → core-common
                → core-data → core-database
                            → core-network
```

---

## 3. 技术栈

| 层级 | 技术选型 | 说明 |
|------|---------|------|
| UI | Jetpack Compose + Material3 | 声明式 UI |
| 导航 | Navigation Compose | 类型安全路由 |
| 状态管理 | StateFlow + ViewModel | 响应式状态 |
| DI | Hilt (Dagger) | 依赖注入 |
| 数据库 | Room | 本地持久化 |
| 网络 | Retrofit + OkHttp + Moshi | API 通信 |
| 图片 | Coil | 图片加载 |
| OCR | ML Kit / PaddleOCR | 文字识别 |
| AI 接口 | OpenAI API / 私有部署 | 错因分析 |
| 后台任务 | WorkManager | 定时同步、提醒 |
| 相机 | CameraX | 拍照识题 |
| 图表 | Vico / MPAndroidChart | 学情可视化 |

---

## 4. 数据架构

### 4.1 数据库设计

```kotlin
// 错题表
@Entity(tableName = "mistakes")
data class MistakeEntity(
    @PrimaryKey val id: String,          // UUID
    val subject: String,                  // 科目
    val questionText: String,             // 题目文本
    val questionImageUri: String?,        // 题目图片
    val answer: String,                   // 正确答案
    val userAnswer: String?,              // 用户答案
    val diagnosis: String,                // AI 诊断
    val knowledgePoints: List<String>,    // 知识点标签
    val difficulty: Int,                  // 难度 1-5
    val reviewCount: Int,                 // 复习次数
    val nextReviewAt: Long,              // 下次复习时间
    val createdAt: Long,                  // 创建时间
    val updatedAt: Long                   // 更新时间
)

// 学习记录表
@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey val id: String,
    val startTime: Long,
    val endTime: Long?,
    val subject: String?,
    val questionsCount: Int,
    val correctCount: Int
)

// 知识点表
@Entity(tableName = "knowledge_points")
data class KnowledgePointEntity(
    @PrimaryKey val id: String,
    val name: String,
    val subject: String,
    val parent: String?,
    val masteryLevel: Float  // 掌握度 0-1
)
```

### 4.2 Repository 模式

```kotlin
interface MistakeRepository {
    fun getMistakes(subject: String?): Flow<List<Mistake>>
    fun getMistakeById(id: String): Flow<Mistake>
    suspend fun addMistake(mistake: Mistake)
    suspend fun deleteMistake(id: String)
    fun getKnowledgeStats(): Flow<List<KnowledgeStat>>
    fun getReviewDue(): Flow<List<Mistake>>
}
```

---

## 5. AI 集成方案

### 5.1 OCR 流程

```
拍照/截屏 → CameraX 获取 Bitmap
         → ML Kit Text Recognition
         → 题目文本提取 + 排版还原
         → 传入 AI 诊断模块
```

### 5.2 AI 诊断流程

```
题目文本 → Prompt 构造（含上下文）
        → 调用 AI API（流式响应）
        → 解析返回：错因 + 解析 + 知识点
        → 存入 Room DB
```

### 5.3 Prompt 模板

```
你是一位专业的学习辅导老师。学生做错了以下题目，请分析：
1. 错误原因（知识盲点/粗心/方法错误）
2. 正确解题思路
3. 涉及的知识点
4. 类似题目的注意事项

题目：{questionText}
学生答案：{userAnswer}
正确答案：{correctAnswer}

请用简洁易懂的语言回答，适合{grade}学生理解。
```

---

## 6. 悬浮窗架构

```kotlin
// 悬浮窗 Service
class FloatingWindowService : Service() {
    // 使用 WindowManager 添加 ComposeView
    // 支持拖动、展开/收起
    // 点击触发：截图 → OCR → AI 诊断
}
```

### 权限要求

| 权限 | 用途 |
|------|------|
| SYSTEM_ALERT_WINDOW | 悬浮窗显示 |
| FOREGROUND_SERVICE | 前台服务保活 |
| CAMERA | 拍照识题 |
| READ_MEDIA_IMAGES | 读取相册图片 |
| POST_NOTIFICATIONS | 通知提醒 |

---

## 7. 项目配置

### 7.1 build.gradle.kts (app)

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.example.education_ai"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
        targetSdk = 36
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    // Compose BOM
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)

    // Navigation
    implementation(libs.navigation.compose)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // Retrofit
    implementation(libs.retrofit2)
    implementation(libs.converter.moshi)

    // ML Kit
    implementation(libs.mlkit.text.recognition)

    // CameraX
    implementation(libs.camerax.core)
    implementation(libs.camerax.camera2)
    implementation(libs.camerax.lifecycle)
    implementation(libs.camerax.view)

    // Charts
    implementation(libs.vico.compose)
}
```

---

## 8. 目录结构（完整）

```
app/src/main/java/com/example/education_ai/
├── EducationAIApp.kt              # Application (Hilt)
├── MainActivity.kt                 # 入口 Activity
├── di/                             # Hilt Modules
│   ├── DatabaseModule.kt
│   ├── NetworkModule.kt
│   └── RepositoryModule.kt
├── navigation/                     # 导航图
│   └── AppNavGraph.kt
└── ui/
    ├── theme/
    │   ├── Color.kt
    │   ├── Theme.kt
    │   └── Type.kt
    └── screens/
        ├── home/                   # 首页
        ├── scan/                   # 拍照识题
        ├── diagnosis/              # AI 诊断结果
        ├── mistakes/               # 错题本
        ├── analysis/               # 学情分析
        └── settings/               # 设置
```
