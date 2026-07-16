# WanLearning-Plus

一款基于 [玩Android](https://www.wanandroid.com/) 开放 API 的 Android 客户端，采用 **Kotlin + Jetpack Compose + Hilt** 构建，遵循 MVVM 架构和多模块分层设计。

## 技术栈

| 类别 | 技术选型 |
|------|----------|
| 语言 | Kotlin 1.9 |
| UI | Jetpack Compose + Material 3 |
| 架构 | MVVM + Repository Pattern |
| DI | Hilt |
| 导航 | Navigation Compose |
| 网络 | Retrofit + OkHttp + Kotlinx Serialization |
| 数据库 | Room + Flow |
| 图片 | Coil |
| 异步 | Coroutines + StateFlow |
| 构建 | Kotlin DSL + Version Catalog |
| 测试 | JUnit4 + MockK + Turbine |

## 项目架构

```
WanLearning-Plus/
├── app/                          # 壳工程 - 单 Activity + NavHost
├── core/                         # 公共基础模块
│   ├── core:common/              # 工具类、扩展函数、常量、TokenManager
│   ├── core:network/             # Retrofit + OkHttp + 拦截器
│   ├── core:database/            # Room 数据库 + DAO
│   ├── core:model/               # 数据模型 (DTO/Entity)
│   ├── core:ui/                  # 公共 UI 组件
│   └── core:testing/             # 测试基础模块
└── feature/                      # 功能模块
    ├── feature:home/             # 首页 - Banner + 文章列表
    ├── feature:project/          # 项目分类 + 项目列表
    ├── feature:wechat/           # 公众号章节 + 文章
    ├── feature:mine/             # 我的 - 登录/收藏/积分
    ├── feature:search/           # 搜索 - 热词/历史/结果
    └── feature:article/          # 文章详情 - WebView
```

## 功能特性

- **首页**: Banner 轮播 + 最新文章列表，下拉刷新 + 上拉加载更多
- **项目**: 分类 Tab 切换 + 项目文章列表
- **公众号**: 章节列表 + 公众号文章浏览
- **我的**: 登录/注册、收藏列表、积分查看
- **搜索**: 热门搜索 + 搜索历史 + 关键词搜索
- **文章详情**: WebView 加载 + 收藏/取消收藏
- **主题**: Material 3 动态取色（Monet）

## 技术亮点

### 1. 多模块分层架构
- 采用 `app + core + feature` 三层模块划分，职责边界清晰
- feature 模块之间互不依赖，通过 app 模块聚合
- core 模块按功能细分（network/database/model/ui/common/testing）

### 2. 网络层设计
- Retrofit + OkHttp + Kotlinx Serialization 全协程方案
- **AuthInterceptor**: Token 内存缓存 + 异步预加载，避免 OkHttp 线程上执行 DataStore 磁盘 I/O
- **CacheInterceptor**: 仅对 GET 请求生效，跳过登录/收藏等不可缓存接口，统一设置 60 秒客户端缓存
- HttpLoggingInterceptor 仅在 Debug 构建中启用，Release 包不输出日志

### 3. 状态管理
- 基于 StateFlow + Sealed Class（`UiState<T>`）统一管理 Loading/Success/Error/Empty 四种状态
- 使用 `collectAsStateWithLifecycle()` 确保生命周期安全

### 4. 数据持久化
- Room + Flow 实现本地数据缓存，支持响应式 UI 更新
- DataStore 存储 Token 和用户登录状态
- 数据库关键字段添加索引优化查询性能

### 5. 质量保障
- **ViewModel 测试**: MockK + Turbine 验证状态流转，CompletableDeferred 模式验证中间状态
- **Repository 测试**: 验证数据源调用逻辑和异常处理
- **DAO 测试**: Room 内存数据库 Instrumented Test
- 共 **93 个测试用例**，覆盖核心业务逻辑

### 6. 性能优化
- Release 构建启用 R8 代码压缩 + 资源缩减（`isShrinkResources = true`）
- 完善的 ProGuard 规则（Kotlinx Serialization / Room / Hilt / Retrofit）
- LazyColumn/LazyRow 使用 `key` 参数优化重组
- WebView 正确释放资源，防止内存泄漏

## 构建运行

### 环境要求
- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 17
- Android SDK 34
- minSdk 26 (Android 8.0)

### 构建命令
```bash
# Debug 构建
./gradlew assembleDebug

# Release 构建（启用 R8）
./gradlew assembleRelease

# 运行单元测试
./gradlew test

# 运行 Instrumented 测试
./gradlew connectedAndroidTest
```

## 数据源

- [玩Android 开放 API](https://www.wanandroid.com/blog/show/2)

## License

```
Copyright 2024 WanLearning-Plus

Licensed under the Apache License, Version 2.0
```
