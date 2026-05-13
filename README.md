# AI 学习监督官

基于 Android + Kotlin + Jetpack Compose 的 AI 学习监督应用。通过 OCR 识别题目、AI 诊断错因、错题追踪，实现学习过程中的实时监督。

## 功能特性

- **拍照识题** — OCR 识别题目文字，支持中文、数学公式、英语
- **AI 诊断** — 自动分析错误原因（知识点不熟/粗心/审题错误等），生成个性化学习建议
- **错题本** — 按科目分类、关键词搜索、收藏重点题、标记掌握状态
- **学情报告** — 知识点掌握度雷达图、科目分布、薄弱点分析、PDF 导出
- **复习系统** — 艾宾浩斯遗忘曲线提醒，自动安排复习计划
- **悬浮窗** — 一键截图识题，不影响其他应用使用
- **AI 模型** — 支持 OpenAI 兼容 API（DeepSeek/Qwen/Claude 等）+ 本地 Gemma 模型

## 技术栈

| 层级 | 技术 |
|------|------|
| UI | Jetpack Compose + Material3 |
| 架构 | MVVM + Clean Architecture |
| 数据库 | Room |
| 网络 | OkHttp |
| OCR | Google ML Kit |
| 后端 | Python FastAPI + SQLAlchemy + JWT |
| 最低版本 | Android 8.0 (API 26) |

## 项目结构

```
app/                          # Android 主模块
├── data/
│   ├── ai/                   # AI 服务层（API + 本地 Gemma）
│   ├── local/                # Room 数据库、DAO、实体
│   ├── ocr/                  # OCR 引擎（ML Kit）
│   ├── remote/               # 网络客户端
│   └── repository/           # 数据仓库
├── navigation/               # 导航路由
├── service/                  # 悬浮窗、复习提醒
├── ui/
│   ├── components/           # 通用组件（StatCard、图表等）
│   ├── screens/              # 页面（Home、Mistakes、Analysis、Profile...）
│   └── theme/                # 主题系统
└── util/                     # 工具类（PDF 导出）

backend/                      # FastAPI 后端
├── auth/                     # JWT 认证
├── models/                   # 数据库模型
└── routes/                   # API 路由
```

## 快速开始

### 环境要求

- Android Studio (JDK 21+)
- Python 3.10+

### 后端

```bash
cd backend
pip install -r requirements.txt
python main.py
```

后端默认运行在 `http://localhost:8000`。

### Android

1. 用 Android Studio 打开项目
2. 启动模拟器或连接真机
3. 运行 `app`

> 模拟器访问后端使用 `http://10.0.2.2:8000`，真机使用电脑局域网 IP。

## API 接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/auth/register` | 注册 |
| POST | `/api/auth/login` | 登录 |
| GET | `/api/auth/me` | 获取用户信息 |
| PUT | `/api/auth/me` | 更新资料 |
| GET | `/health` | 健康检查 |

## AI 模型配置

在 APP 设置页面可配置：

- **API 模式** — 输入 API Key + Base URL，支持所有 OpenAI 兼容格式
- **本地 Gemma** — 使用 Google AI Edge 在设备端运行模型

## License

MIT
