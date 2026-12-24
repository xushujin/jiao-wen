# 需求逐项核对表（2026-12-22）

状态说明：
- **已验证**：有自动化测试或模拟器实际操作作为证据；
- **已实现，未在线验证**：代码 / 静态检查完成，但缺少真实环境（如 GitHub 托管 runner、物理手机）；
- **假设 / 取舍**：需求存在冲突或占位符，已按文档说明作出选择。

| # | 需求 | 实现位置 | 验证证据 | 状态 |
| --- | --- | --- | --- | --- |
| 1 | Kotlin + Jetpack Compose 原生 Android 应用，名为 JiaoWen（筊问） | `app/build.gradle.kts`、`MainActivity.kt`、`ui/`、`res/values/strings.xml`（`app_name=筊问`） | Debug / Release APK 在 API 36 模拟器安装运行；`aapt2 dump badging` 显示 label `筊问` | 已验证 |
| 2 | 输入问题 | `ui/screens/AskScreen.kt`（state-based `BasicTextField`、120 字限制、示例问题）、`AppViewModel.updateQuestion` | 模拟器 IME 输入（`adb shell input text`）与示例问题点击；字数计数同步 | 已验证 |
| 3 | 默认用陀螺仪（配合加速度计）检测上下摇动 / 甩动触发投掷，左右晃动不触发 | `domain/ShakeDetector.kt`、`sensor/ShakeSensorController.kt`、`JiaoWenApp.kt`（`LifecycleResumeEffect` 仅问卦页前台监听） | `ShakeDetectorTest` 22 项通过（含左右 / 前后 / 水平占优对角晃动拒绝、竖向占优与横屏轴换算触发）；模拟器注入左右晃动（acceleration X + gyroscope Y）不触发，注入上下晃动（acceleration Y + gyroscope X）成功触发并落定 | 已验证（模拟器虚拟传感器 + 方向门控单测）；物理手机未验证 |
| 4 | 按传统标准投掷一对两枚筊杯并展示阴 / 阳 / 圣杯结果与简明解读 | `domain/JiaobeiRules.kt`、`domain/TossGenerator.kt`、`ui/components/Cups.kt`、`AskScreen.ResultCard` | `JiaobeiRulesTest` 16 项、`ShakeDetectorTest` 22 项、`TossGeneratorTest` 4 项；覆盖 4 种组合（阳阴 / 阴阳各有一套圣杯爻象）+ 3 卦象 × 8 场景（事业 / 学业 / 财运 / 感情 / 健康 / 出行 / 人际 / 抉择）；结果卡、卦历详情、分享文本均展示全场景参考 | 已验证 |
| 5 | 历史记录 | `data/db/*`（Room v3）、`ui/screens/HistoryScreen.kt`、`AppViewModel` | 仪器测试 8 项通过；Release 包写入卦历、打开详情、二次确认删除并回到空状态；空状态 / 列表截图 | 已验证（收藏星标、筛选切换、清空全部弹窗未逐项点击） |
| 6 | 分享 | `util/Share.kt`、`JiaobeiRules.formatShareText`、结果卡片 / 详情弹窗按钮 | 模拟器点击「分享此卦」打开系统分享面板并显示完整文本预览；单测校验分享文本字段 | 已验证 |
| 7 | 简洁民俗风 UI + 新拟态风格 + 多套配色主题 | `ui/theme/AppTheme.kt`、`ui/components/*`、`ThemeSheet.kt`、`FolkBackground` | 4 套主题截图；`dropShadow` / `innerShadow` 新拟态卡片、按钮、筊盘 | 已验证 |
| 8 | 主题切换全局生效；同一个设置只有一套实现 | `data/settings/SettingsRepository.kt`（唯一 DataStore 键 `app_theme`）、`AppViewModel.theme`、`components/ThemeSheet.kt`（唯一选择面板） | 切青岚后强杀重启仍为青岚；墨夜下卦历 / 关于页即时变深色；代码中仅一处 `stringPreferencesKey` | 已验证 |
| 9 | 传感器不可用时降级为手动投掷按钮 | `sensor/SensorAvailability`、`AskScreen` 手动按钮与提示、`AppViewModel.sensorAvailability` | 手动按钮路径已实测；`Unavailable` 分支在模拟器（有传感器）无法自然进入 | 已实现，未在无传感器设备验证 |
| 10 | 不引第三方 UI 库 / DI 框架；核心能力自实现 | `gradle/libs.versions.toml`、`di/AppContainer.kt`、`domain/*`、`data/update/*`、`ui/components/Icons.kt` | 依赖仅 AndroidX / Jetpack / Kotlin；无 Hilt、Koin、OkHttp、Retrofit、Coil、第三方图标库；图标 Canvas 自绘 | 已验证 |
| 11 | 数据存储方案（占位符） | Room 2.8.5 + DataStore 1.3.0 | 见 #5、#8 | 假设 / 取舍（README 第 5 节） |
| 12 | schema 变更显式迁移，禁止 destructive migration | `HistoryDatabase.MIGRATION_1_2`、`ALL_MIGRATIONS`、`AppContainer` 的 `addMigrations`、导出的 `1.json` / `2.json` | `HistoryDatabaseMigrationTest` 2 项通过；`grep fallbackToDestructive` 无结果 | 已验证 |
| 13 | 关于页：应用名 + 版本号 + 技术栈 + 支持范围 + 权限说明 | `ui/screens/AboutScreen.kt`、`BuildConfig.TECH_STACK` / `SUPPORT_RANGE`（由构建脚本从版本目录注入） | 模拟器 About 页截图；`aapt2` 与 `dumpsys package` 版本号一致 | 已验证 |
| 14 | 签名两条通道：本地 `keystore.properties` / CI 环境变量 | `app/build.gradle.kts` 签名解析与配置阶段校验、`keystore.properties.example` | 两条通道分别本地构建 Release 成功；`apksigner verify` 通过；不完整配置与缺失配置分别给出中文错误 | 已验证（测试 keystore） |
| 15 | 打 tag 触发 CI 构建 + 自动发布 Release | `.github/workflows/release.yml` | `actionlint 1.7.12` 通过；tag `v1.0.0` / `v1.0.1` / `v1.0.2` 均触发成功，最新 run `50977974623`，Release 已发布 APK + `.sha256` | 已验证（最新 v1.0.2 仍不含精致杯身 / 新 Logo / 全场景解读，待推 v1.0.3） |
| 16 | 只有推送 tag 才能触发 CI 构建 | `.github/workflows/release.yml` 仅含 `on.push.tags: ['v*.*.*']` | 文件检查无 `branches` / `pull_request` / `workflow_dispatch`；仅推送 tag `v1.0.0` 后产生 1 次 run | 已验证（静态 + 实际运行） |
| 17 | README 覆盖构建、签名、发版全流程；给出 GitHub 仓库 Actions 参数与值 | `README.md` 第 6–8 节，尤其 8.3 参数表 | 参数名与工作流 `secrets.*` 逐一核对一致 | 已验证（文档与代码核对） |
| 18 | 使用最新稳定类库 | `gradle/libs.versions.toml` | AGP 9.5.3、Gradle 9.9.4、Kotlin 2.5.0、Compose BOM 2026.12.00、Room 2.8.5、DataStore 1.3.0、Coroutines 1.11.0、Lifecycle 2.11.1 等；Actions 为 checkout@v7 / setup-java@v6 / setup-gradle@v6 | 已验证（查询 Maven / GitHub 最新稳定版本） |
| 19 | 应用内更新，带下载进度，更新源为 GitHub | `data/update/*`、`AppViewModel` 更新状态机、`AboutScreen.UpdateSection` | 本地模拟 Release 端到端：检查到 v1.0.1 → 14% 进度（4.9 / 35.4 MB）→ 校验通过 → 授权 → 系统安装成功（versionCode 10001）；真实 GitHub API 403 限流错误提示 | 已验证（本地模拟 Release + 真实 APK）；真实仓库在线更新成功路径未验证 |
| 20 | 编译零警告 | `app/build.gradle.kts`（`allWarningsAsErrors = true`、`lint.warningsAsErrors = true`） | 最终 `:app:testDebugUnitTest :app:lintRelease :app:assembleRelease --warning-mode=fail` 通过，无编译 / 配置 / lint 警告 | 已验证 |
| 21 | 核心逻辑有单测 | `app/src/test/`、`app/src/androidTest/` | JVM 72 / 72 通过；仪器 8 / 8 通过 | 已验证 |
| 22 | 文档与代码逐项核对一致 | `README.md`、本表、`libs.versions.toml`、`app/build.gradle.kts` | 版本、minSdk、测试数量、APK 大小、命令、Actions 参数逐项核对 | 已验证 |
| 23 | 二进制 / 格式解析用真实文件验证 | `app/src/test/resources/fixtures/`、`ApkDownloaderTest`、`GitHubReleaseParserTest`、模拟器更新流程 | 真实 GitHub API JSON（termux v0.118.3）解析；真实 PNG 下载后用 `ImageIO` 解码；真实 37 MB APK 下载、SHA-256 校验、签名校验并由系统安装 | 已验证 |
| 24 | 使用跨平台框架实现 | — | 需求与「原生 Android」冲突，按原生实现并在 README 第 1 节说明 | 假设 / 取舍（未实现跨平台） |
| 25 | 不确定处明确标注，不把未验证说成通过 | `README.md` 11.3 节、本表状态列 | 列出物理手机传感器、无传感器降级、真实仓库在线更新成功路径、音效听感等未验证项 | 已验证（文档透明） |
| 26 | 投掷与落定音效 | `res/raw/toss_swoosh.wav`、`toss_clack.wav`、`audio/SoundEffects.kt`、`AppViewModel.toss`、`TossStage` 落地回调 | 真实录音剪辑（Mixkit Sound Effects Free License）：Fast whoosh transition 挥动声；Small wood plank pile drop + Wood hard hit + Wood plank dominoes fall 合成双杯错开落地与三次轻弹；移除圣杯提示音 | 已验证（资源打包、播放调用链）；模拟器 -no-audio 未实际听音 |
| 27 | 筊杯美术与动态效果 | `drawable-nodpi/jiaobei_*.png`、`ui/components/Cups.kt` | 按用户确认的目标参考图裁切抠图：朱漆凸背（高光/木纹/金边/侧壁）+ 同色系木纹平面；透明 PNG；多关键帧拟人动作（握杯→后引→前甩→脱手翻滚→落地轻弹→停稳）、拖尾与涟漪 | 已实现并经模拟器截图与投掷流程复核 |
| 28 | App Logo 与自适应图标 | `drawable-nodpi/jiaobei_logo.png`、`ic_launcher_foreground.png`、`mipmap-anydpi/ic_launcher*.xml`、`Chrome.kt`、`AboutScreen.kt` | 生图接口生成双月牙金云纹徽标，抠图后用于顶栏 / 关于页；自适应图标前景 + 深墨底 `#16100E`，含 monochrome 层 | 已实现并经模拟器桌面、关于页截图复核 |
| 29 | 掷筊结果可下载为与界面一致的图片 | `ui/components/ResultCard.kt`、`util/ImageExport.kt`、`AskScreen`、`HistoryScreen` | 结果卡与卦历详情均可打开「结果图片预览」；用 GraphicsLayer 实时捕获同一套 ResultCard（隐藏操作按钮），保存到相册 `Pictures/JiaoWen`；模拟器实测保存 1080×2046 PNG 并拉取确认内容完整 | 已验证（Android 10+ MediaStore）；Android 9 专属目录回退未在 API 28 设备实测 |
