# 筊问 JiaoWen

> 以一对筊杯，问一件心事。

**JiaoWen（筊问）** 是一个用 **Kotlin + Jetpack Compose** 写成的原生 Android 应用：写下问题，轻摇手机（陀螺仪 + 加速度计）或点按按钮投掷一对筊杯，查看阴 / 阳 / 圣杯结果与简明解读，并自动记入本机卦历。界面采用新拟态（Neumorphism）语言与民俗配色，支持四套主题、分享、关于页与基于 GitHub Releases 的应用内更新。

<p>
  <img src="docs/screenshots/01-home-cinnabar.png" width="220" alt="问卦页 · 参考图筊杯" />
  <img src="docs/screenshots/02-result-reading.png" width="220" alt="结果卡 · 全场景解读" />
  <img src="docs/screenshots/07-export-preview.png" width="220" alt="结果图片预览" />
</p>
<p>
  <img src="docs/screenshots/08-saved-result.png" width="220" alt="保存到相册的结果图片" />
  <img src="docs/screenshots/05-app-icon.png" width="220" alt="桌面图标" />
  <img src="docs/screenshots/06-about.png" width="220" alt="关于页 · Logo" />
</p>

截图来自 Android 16（API 36）模拟器上的实际运行画面，未做 UI 合成。

> 逐项需求对照与验证状态见 [`docs/requirements-checklist.md`](docs/requirements-checklist.md)。

> **当前发版状态（2026-12-22）**：仓库 `xushujin/jiao-wen` 已依次发布 `v1.0.0`、`v1.0.1`、`v1.0.2`（最新 run `50977974623` 成功）；`v1.0.2` 对应两枚筊杯 + 匹配轮廓平面杯。**本次「精致杯身 / 新 Logo / 全场景解读」改动尚未提交与推送**，待提交后建议打 `v1.0.3`（versionCode 10003）发布。

---

## 1. 功能

- **问卦**：输入所问之事（最多 120 字，提供三条示例问题），默认通过陀螺仪 + 加速度计融合检测**上下（屏幕竖向）**摇动 / 甩动触发投掷；左右、前后晃动不触发，横屏时自动按屏幕方向换算竖向轴；一对筊杯腾空翻转、落地回弹后落定，展示每枚阴 / 阳与总卦象（圣杯 / 阳杯 / 阴杯）、签语、解读与建议。
- **降级手动投掷**：陀螺仪或加速度计任一缺失（`SensorAvailability.Unavailable`）时，界面显示「手动模式 · 原因」，并始终保留手动「投掷筊杯」按钮；检测不到传感器、摇动幅度不足或用户不便摇动时都可手动投掷。
- **卦历**：每次落定自动写入本机 Room 数据库；支持按全部 / 圣杯 / 阳杯 / 阴杯 / 收藏筛选，查看详情、收藏、分享、单条删除、清空全部（删除均有二次确认）。
- **分享与保存图片**：问卦结果与卦历详情均可调起系统分享面板分享纯文本卦象；也可将结果卡片（与界面同一套 Compose 组件、自动隐藏操作按钮）实时渲染为 PNG，在预览弹窗确认后保存到相册 `Pictures/JiaoWen`（Android 10+ 走 MediaStore 无需存储权限；Android 9 保存到应用专属图片目录并触发媒体扫描）。
- **主题**：朱砂、青岚（浅色宣纸系）与墨夜、紫檀（深色夜读系）四套主题；切换后全局即时生效并持久化。全应用只有**一个**主题面板组件、**一份** DataStore 设置与**一个** `SettingsRepository`，界面不保存主题副本。
- **关于页**：应用名、版本号（`BuildConfig.VERSION_NAME` / `VERSION_CODE`）、技术栈（由构建脚本从版本目录注入）、支持范围、权限说明、掷筊规则与免责声明、应用更新。
- **应用内更新**：从 GitHub Releases 最新正式版检查更新，展示版本说明与安装包大小；下载时显示百分比、进度条与已下载字节数，可取消；下载后校验 SHA-256（Release 提供 `digest` 时）、包名、versionCode 与签名证书；通过后经系统「安装未知应用」授权流程调起系统安装器，授权返回后自动继续安装。
- **隐私**：问题与卦历只保存在本机；应用不申请存储、位置、相机、通讯录等权限，且 `allowBackup=false`、备份规则排除全部数据。

> **范围说明（重要）**
> 1. 需求中「原生 Android + Kotlin + Jetpack Compose」与「使用跨平台框架实现」互相冲突。本项目按更具体的前者实现为**原生 Android 应用**，未使用 Flutter / React Native / Compose Multiplatform；领域层（规则、随机、摇动检测、版本比较、解析、下载）保持纯 Kotlin / JVM，可独立测试与复用。
> 2. 数据存储方案（需求占位符「【存储方案】」）选择 **Room 2.8.5（卦历，schema v3，显式迁移 1→2→3）+ DataStore Preferences 1.3.0（主题）**。
> 3. 需求未给出 GitHub 仓库地址，本地默认更新源设为 `hatim/jiao-wen`（可在 `gradle.properties` 的 `updateRepo` 修改）；**CI 构建会用 `${{ github.repository }}` 自动覆盖**，因此推送到任意实际仓库后，Release 里的 APK 会自动指向该仓库。
> 4. 早期需求描述为「三枚筊杯」，但传统标准是一对两枚；已按传统标准修正为两枚（见第 2 节）。历史数据经显式 2→3 迁移保留卦象，应用内「掷筊小识」与关于页均说明：慎重场合常连续掷三次圣杯，这里的“三”指次数，不是筊杯数量。

---

## 2. 掷筊规则（传统标准：一对两枚）

传统杯珓 / 筊杯是**一对两枚**，每枚都有一面凸（阴）与一面平（阳）。两枚落地后共 4 种组合，各 1/4；掩码 `faces_mask` 的第 0/1 位分别对应左 / 右，阳 = 1、阴 = 0。

| 筊面（左→右） | 组合 | 卦象 | 概率 |
| --- | --- | --- | --- |
| 阴 阴 | 两阴（凸面朝上） | 阴杯（怒杯） | 1/4 |
| 阳 阴 | 一阴一阳 | 圣杯（圣筊） | 1/4 |
| 阴 阳 | 一阴一阳 | 圣杯（圣筊） | 1/4 |
| 阳 阳 | 两阳（平面朝上） | 阳杯（笑杯） | 1/4 |

合计：**圣杯 1/2、阳杯 1/4、阴杯 1/4**。民俗中「慎重起见连续掷三次圣杯」的“三”指**投掷次数**，不是筊杯数量。规则与文案集中在 `domain/JiaobeiRules.kt`；`domain/TossGenerator.kt` 使用 `kotlin.random.Random` 自实现投掷，不使用现成占卜 / 随机结果库。结果仅供民俗文化体验与娱乐，不构成医疗、投资、法律等专业建议。

### 结果与全场景解读

- **4 种筊面组合全部覆盖**：`阳 · 阴` 与 `阴 · 阳` 同属圣杯，但按左右爻象分别给出「阳开阴合，先声后定」与「阴敛阳生，先静后成」两套签语、解读与建议；`阳 · 阳` 为阳杯 / 笑杯，`阴 · 阴` 为阴杯 / 怒杯。
- **3 种卦象 × 8 类生活场景**：每种卦象都提供 **事业、学业、财运、感情、健康、出行、人际、抉择** 八类简明参考（共 24 条场景文案），结果卡默认全部展示，卦历详情同步展示，分享文本也附带完整场景参考。
- 文案集中在 `domain/JiaobeiRules.kt`，历史记录仍只存 `faces_mask`，由规则实时推导解读；新增场景时无需数据库迁移。

### 音效与动效

- `res/raw/toss_swoosh.wav` 与 `toss_clack.wav` 是**真实录音剪辑**的 PCM WAV，来源为 Mixkit Sound Effects（Mixkit Sound Effects Free License，可用于商业 / 非商业成品，禁止单独转售素材）：
  - `toss_swoosh.wav`：剪辑自 *Fast whoosh transition*（#1490），峰值对齐动画脱手时刻；
  - `toss_clack.wav`：由 *Small wood plank pile drop*（#3141）、*Wood hard hit*（#2182）、*Wood plank dominoes fall*（#3136）三组真实木板录音合成——两枚筊杯错开约 75ms 落地，随后三次逐渐减弱的轻弹；
  - `audio/SoundEffects.kt` 用 Android 系统 `SoundPool` 自实现播放，不引入第三方音频库。抛起时播放挥动声，落地帧播放撞击与弹跳声；**圣杯揭晓不再附加任何提示音**，避免不真实的“魔法音效”。
- `app/src/main/res/drawable-nodpi/jiaobei_yin.png` 与 `jiaobei_yang.png` 按用户确认的目标参考图裁切抠图：朱漆凸背（圆润高光、细木纹、金边与深色侧壁）与同色系木纹平面（金边、侧壁厚度），保留透明背景，两枚形态统一为真实筊杯的弧形半月。
- `jiaobei_logo.png` 是此前用生图接口生成的 App Logo：朱漆与浅木两枚月牙环抱成圆、金色云纹与金印点；抠图后作为顶栏 / 关于页徽标，并用 `ic_launcher_foreground.png` + 深墨底色 `#16100E` 制作 Android 自适应图标（含 monochrome 层）。生图 API 密钥不写入仓库。
- `ui/components/Cups.kt` 使用 `ImageBitmap.imageResource` 加载这两张真实照片，按设计框等比缩放绘制；投掷采用多关键帧动作轨迹：双手握杯 → 向后引 → 向前甩 → 脱手翻滚 → 落地轻弹 → 轻晃停稳，翻转时横向压缩模拟侧影，并随高度改变投影，配合运动拖尾与落地涟漪。

---

## 3. 技术栈与版本

版本以 `gradle/libs.versions.toml` 为准；关于页「技术栈」一栏由构建脚本注入同一组版本号，避免文档与代码漂移。

| 项 | 版本 | 说明 |
| --- | --- | --- |
| 语言 | Kotlin 2.5.0 | AGP 9.5 内置 Kotlin；通过 Compose 编译器插件 2.5.0 对齐 KGP 版本 |
| UI | Jetpack Compose BOM 2026.12.00 | Compose UI / Foundation / Animation 1.13.1，Material 3 1.5.0（仅基础组件；界面与图标以自绘为主，筊杯与 Logo 使用生图资源） |
| 构建 | AGP 9.5.3 / Gradle 9.9.4 / KSP 2.3.16 | JDK 21；`compileSdk = 37`、`compileSdkMinor = 2`（Android 17.2）、`targetSdk = 37`、`minSdk = 28`（Android 9） |
| 构建工具 | Android SDK Build-Tools 37.0.0 | `apksigner` 校验 Release 签名 |
| Activity | androidx.activity:activity-compose 1.13.1 | 单 Activity + Compose，`enableEdgeToEdge()` |
| Lifecycle | androidx.lifecycle:* 2.11.1 | `viewModel`、`collectAsStateWithLifecycle`、`LifecycleResumeEffect` |
| Core | androidx.core:core-ktx 1.20.0 | `FileProvider`、`toUri` 等 KTX |
| 存储 | Room 2.8.5 + DataStore Preferences 1.3.0 | 卦历数据库 + 主题设置 |
| 协程 | kotlinx-coroutines 1.11.0 | 主线程外 IO、超时与取消 |
| 序列化 | kotlinx-serialization-core 1.13.0 | 显式对齐传递依赖：Lifecycle 2.11.1 带 1.7.3，而 Room 2.8.5 的 `room-migration`（`MigrationTestHelper`）需要 ≥1.8.1；应用代码不直接使用 |
| 解析 | Android 平台 `org.json`；单测使用 org.json 20261213 | GitHub Release JSON 解析，无第三方 JSON 库 |
| 测试 | JUnit 4.13.2、AndroidX Test ext:junit 1.3.0 / runner 1.7.0 / core 1.7.0、room-testing 2.8.5 | 62 个 JVM 单测 + 7 个仪器测试 |
| CI | actions/checkout@v7、actions/setup-java@v6（Temurin 21）、gradle/actions/setup-gradle@v6、GitHub CLI（runner 内置） | 仅推送 tag 触发 |

**不引入第三方 UI 库 / DI 框架**：没有 Hilt / Koin / Ktor / OkHttp / Retrofit / Coil / 第三方图标库。依赖注入由 `di/AppContainer.kt` 手写组装；图标由 `ui/components/Icons.kt` 用 Canvas 路径绘制；新拟态阴影由 Compose `dropShadow` / `innerShadow` 自建；摇动检测、掷筊规则、随机投掷、GitHub API 客户端、APK 下载器、更新包校验全部自实现。

---

## 4. 工程结构

```text
.
├── app/
│   ├── build.gradle.kts                 # 版本注入、双通道签名、Room schema 导出、零警告/lint 配置
│   ├── proguard-rules.pro
│   ├── schemas/com.jiaowen.app.data.db.HistoryDatabase/
│   │   ├── 1.json                       # 导出的 v1 schema
│   │   ├── 2.json                       # 导出的 v2 schema
│   │   └── 3.json                       # 导出的 v3 schema（两筊掩码映射）
│   └── src/
│       ├── main/java/com/jiaowen/app/
│       │   ├── JiaoWenApplication.kt    # 持有 AppContainer
│       │   ├── MainActivity.kt          # 单 Activity + enableEdgeToEdge
│       │   ├── di/AppContainer.kt       # 手写依赖容器（无 DI 框架）
│       │   ├── domain/                  # 纯 Kotlin：CupFace、JiaobeiRules、TossGenerator、ShakeDetector、SemVer、AppTheme
│       │   ├── data/db/                 # Room Entity / Dao / Database(v3 + MIGRATION_1_2 + MIGRATION_2_3) / HistoryRepository
│       │   ├── data/settings/           # DataStore + SettingsRepository（唯一主题设置）
│       │   ├── data/update/             # GitHubReleaseParser/Client、ApkDownloader、ApkVerifier、ApkInstaller、AppUpdater
│       │   ├── sensor/                  # ShakeSensorController（陀螺仪 + 加速度计）
│       │   ├── audio/SoundEffects.kt    # SoundPool 自实现音效播放（无第三方音频库）
│       │   ├── ui/                      # AppViewModel、JiaoWenApp、theme/、components/（含 ResultCard）、screens/
│       │   └── util/                    # 时间/字节格式化、系统分享、结果图保存（ImageExport）
│       ├── main/res/                    # 主题 XML、自适应图标、生图筊杯与 Logo PNG、FileProvider、备份规则
│       ├── debug/                       # 仅 debug 允许访问 10.0.2.2/localhost 明文 HTTP（本地更新联调）
│       ├── test/                        # 72 个 JVM 单测 + fixtures（真实 GitHub API JSON、真实 PNG、JiaoWen Release fixture）
│       └── androidTest/                 # Room 读写测试 + 1→2、2→3 迁移测试
├── gradle/libs.versions.toml
├── gradle.properties                    # updateRepo 等本地配置
├── keystore.properties.example          # 本地签名配置示例（真实文件不入库）
├── .github/workflows/release.yml        # 唯一 CI：仅 tag 触发构建并发布 Release
└── docs/screenshots/                    # README 截图
```

数据流：Compose 界面 → `AppViewModel`（唯一状态源）→ `HistoryRepository` / `SettingsRepository` / `AppUpdater`；主题 `StateFlow<AppTheme>` 由 `SettingsRepository.theme` 驱动并下发给 `JwTheme`。

---

## 5. 数据存储与显式迁移

### Room（卦历）

- 数据库 `jiaowen.db`，当前 `version = 2`，单表 `history`：

| 列 | 类型 | 说明 |
| --- | --- | --- |
| `id` | INTEGER PK AUTOINCREMENT | 主键 |
| `question` | TEXT NOT NULL | 问题（保存前 `trim()`） |
| `faces_mask` | INTEGER NOT NULL | 两枚筊面掩码（bit0/1 = 左/右，阳=1），取值 0..3 |
| `source` | TEXT NOT NULL | `SENSOR` / `MANUAL` |
| `created_at` | INTEGER NOT NULL | 毫秒时间戳 |
| `is_favorite` | INTEGER NOT NULL DEFAULT 0 | v2 新增：收藏 |

- 卦象、解读、筊面不重复入库，由 `faces_mask` 通过 `JiaobeiRules` 实时推导，保证规则与历史展示永远一致。
- `HistoryDatabase.MIGRATION_1_2` 显式执行 `ALTER TABLE history ADD COLUMN is_favorite INTEGER NOT NULL DEFAULT 0`；`AppContainer` 使用 `.addMigrations(*HistoryDatabase.ALL_MIGRATIONS)`。代码中**不存在** `fallbackToDestructiveMigration` / `fallbackToDestructiveMigrationOnDowngrade`。
- `1.json` / `2.json` / `3.json` 均由对应版本实体真实构建导出；`MigrationTestHelper` 测试 1→2（旧数据保留、`is_favorite` 默认为 0）与 2→3（旧三筊掩码 0..7 按卦象不变映射为两筊掩码 0..3），并验证迁移后仍可更新收藏、插入新行。
- 2→3 是有损但**卦象不变**的映射：旧 `0/1/2/4`（阴杯）→ 新 `0`（阴阴）；旧 `3/5/6`（圣杯）→ 新 `1/2`（一阴一阳）；旧 `7`（阳杯）→ 新 `3`（阳阳）。逐枚筊面细节无法从旧数据恢复，但每条历史的卦象、解读与分享文本保持一致。
- 新增后续版本的固定流程：修改 Entity/Dao → 递增 `version` → 新增对应 `MIGRATION_x_y` 并加入 `ALL_MIGRATIONS` → 重新构建导出新 schema JSON → 在 `HistoryDatabaseMigrationTest` 增加迁移用例；禁止以清库代替迁移。

### DataStore（主题）

- 文件名 `jiaowen_settings`，唯一键 `app_theme`，值为 `AppTheme.name`（`CINNABAR` / `JADE` / `INK` / `SANDAL`），缺失或未知值回落到 `CINNABAR`。
- 写入只发生在 `SettingsRepository.setTheme()`；读取只有 `SettingsRepository.theme`；`AppViewModel.theme` 用 `stateIn(Eagerly)` 暴露；`ThemeSheet` 的选中态完全由外部传入的 `currentTheme` 决定。顶栏配色按钮与关于页「更换主题」打开的是同一个 `ThemeSheet`。
- 已实测：切到「青岚」后 `adb shell am force-stop` 再启动，主题仍为青岚；切到「墨夜」后全局页面（卦历、关于）即时变为深色。

---

## 6. 本地构建与测试

环境要求：

- JDK 21（CI 与本地验证均使用 Temurin / Oracle JDK 21；AGP 9.5 最低 JDK 17）。
- Android SDK：`platforms;android-37.2`、`build-tools;37.0.0`、`platform-tools`。用 `ANDROID_HOME` 或未入库的 `local.properties` 指定 SDK 路径。
- 首次构建需联网下载 Gradle 9.9.4 与依赖。

```bash
# 调试构建（applicationId = com.jiaowen.app.debug）
./gradlew :app:assembleDebug

# JVM 单元测试（62 个）
./gradlew :app:testDebugUnitTest

# Release Lint（warningsAsErrors = true，当前 0 error / 0 warning）
./gradlew :app:lintRelease

# 仪器测试（需已启动模拟器或连接真机；7 个）
./gradlew :app:connectedDebugAndroidTest

# 签名 Release（需先配置第 7 节的任一签名通道）
./gradlew :app:assembleRelease
```

说明：

- `app/build.gradle.kts` 设置 `kotlin.compilerOptions.allWarningsAsErrors = true`，CI 与本地验证命令附加 `--warning-mode=fail`；Kotlin 编译与 Gradle 配置阶段均按零警告校验。
- AGP 9.5 默认只生成 `testDebugUnitTest`（没有 `testReleaseUnitTest`），CI 同样执行 `:app:testDebugUnitTest`。
- 版本可覆盖：`-PappVersionName=1.2.3 -PappVersionCode=10203`；`versionCode` 缺省由 `MAJOR*10000 + MINOR*100 + PATCH` 计算。
- 更新源可覆盖：`-PupdateRepo=OWNER/REPO`（默认取 `gradle.properties` 的 `updateRepo=hatim/jiao-wen`）；`-PupdateApiBase=...` 仅供本地联调（例如 debug 包指向 `http://10.0.2.2:8787`）。
- 未配置任何签名时，`assembleRelease` / `bundleRelease` / `assemble` / `bundle` / `build` 会在**配置阶段**直接失败并给出中文提示，不会悄悄产出未签名 APK；`assembleDebug`、单测、lint 不受影响。

---

## 7. Release 签名（两条通道）

签名配置在 `app/build.gradle.kts` 中完成，同一字段按「本地 `keystore.properties` 优先，环境变量补齐」解析；**只要出现任意一项签名配置，四项必须齐全**，否则配置阶段直接报错列出缺失项。

| `keystore.properties` 键 | CI 环境变量 | 含义 |
| --- | --- | --- |
| `storeFile` | `ANDROID_KEYSTORE_FILE` | keystore 文件路径（本地相对项目根目录或绝对路径；CI 为解码后的绝对路径） |
| `storePassword` | `ANDROID_KEYSTORE_PASSWORD` | keystore 存储密码 |
| `keyAlias` | `ANDROID_KEY_ALIAS` | 签名密钥别名 |
| `keyPassword` | `ANDROID_KEY_PASSWORD` | 密钥密码 |

### 通道一：本地 `keystore.properties`

`release/jiaowen-release.jks` 是**你自己的正式签名密钥**，不会随仓库提供，需要首次发版前生成一次（如果已有该应用的旧 keystore，请直接复用，不要重新生成）：

```bash
mkdir -p release
keytool -genkeypair -v \
  -keystore release/jiaowen-release.jks \
  -alias jiaowen -keyalg RSA -keysize 4096 -validity 10000 \
  -storepass '<存储密码>' -keypass '<同一个密码>' \
  -dname "CN=JiaoWen, OU=Release, O=JiaoWen, L=Hangzhou, ST=Zhejiang, C=CN"

# 确认密钥已生成
keytool -list -keystore release/jiaowen-release.jks -alias jiaowen

cp keystore.properties.example keystore.properties
# 编辑 keystore.properties，填入真实密码；storeFile=release/jiaowen-release.jks
./gradlew :app:assembleRelease
```

> JDK 9+ 的 `keytool` 默认生成 PKCS12 keystore，`-keypass` 与 `-storepass` 不一致时会被忽略并产生告警，导致 Gradle 用不同的 `keyPassword` 签名失败；因此建议两个密码保持一致。若确实需要不同密码，请在 `keytool` 命令中加 `-storetype JKS`，并在 `keystore.properties` 中填写对应的两个密码。请妥善备份 keystore 与密码：丢失后已安装用户将无法通过应用内更新覆盖升级。

`keystore.properties`、`*.jks`、`*.keystore`、`release/` 均已在 `.gitignore` 中，禁止入库。

### 通道二：环境变量（CI 使用）

```bash
export ANDROID_KEYSTORE_FILE=/absolute/path/jiaowen-release.jks
export ANDROID_KEYSTORE_PASSWORD='<存储密码>'
export ANDROID_KEY_ALIAS='jiaowen'
export ANDROID_KEY_PASSWORD='<密钥密码>'
./gradlew :app:assembleRelease
```

两条通道均已本地实测：`keystore.properties` 与四个环境变量分别构建出签名 APK，`apksigner verify` 通过（APK Signature Scheme v2）。

---

## 8. GitHub Actions 发版流程（仅推送 tag 触发）

工作流文件：`.github/workflows/release.yml`。

```yaml
on:
  push:
    tags:
      - 'v*.*.*'
```

**只有推送形如 `vMAJOR.MINOR.PATCH` 的 tag 才会触发 CI 构建与发布**；分支推送、Pull Request、手动触发均不会触发（工作流未配置 `push.branches`、`pull_request`、`workflow_dispatch`）。工作流 `permissions: contents: write`，使用 `${{ github.token }}` 调用 `gh release`。

### 8.1 GitHub Flow 协作约定

1. `main` 保持可发布；每个改动从 `main` 切出短生命周期分支（如 `feature/in-app-update`）。
2. 本地执行 `./gradlew :app:testDebugUnitTest :app:lintRelease` 与必要的仪器测试；提交 PR，经 review 后合并回 `main`。
3. 合并后更新版本并打 tag（tag 指向 `main` 上的发布提交）：
   ```bash
   git checkout main && git pull --ff-only
   git tag -a v1.0.0 -m "JiaoWen 1.0.0"
   git push origin v1.0.0
   ```
4. 推送 tag 后，Release 工作流自动：校验 tag → 解码 keystore → 跑单测 / lint / 签名构建 → `apksigner verify` → 生成 `JiaoWen-<version>.apk` 与 `.sha256` → 发布 GitHub Release（`--latest`）。
5. 再次发布：打更高的 tag（如 `v1.0.1`，`versionCode` 10001），应用内更新即可识别。

版本映射（工作流与 `app/build.gradle.kts` 保持一致）：

| Tag | versionName | versionCode |
| --- | --- | --- |
| `v1.0.0` | `1.0.0` | `10000` |
| `v1.0.1` | `1.0.1` | `10001` |
| `v1.2.3` | `1.2.3` | `10203` |

`MINOR` 与 `PATCH` 必须为 0..99，否则工作流失败；tag 必须严格为 `vX.Y.Z`。

### 8.2 工作流步骤

1. `actions/checkout@v7`（`fetch-depth: 0`，用于生成版本间变更说明；`persist-credentials: false`）。
2. `actions/setup-java@v6`（Temurin 21）。
3. `gradle/actions/setup-gradle@v6`（Gradle 缓存）。
4. 校验 tag、计算 `version_name` / `version_code`。
5. 将 `secrets.ANDROID_KEYSTORE_BASE64` 解码到 `$RUNNER_TEMP/jiaowen-release.keystore`，写入 `ANDROID_KEYSTORE_FILE`。
6. 执行 `./gradlew :app:testDebugUnitTest :app:lintRelease :app:assembleRelease -PappVersionName=... -PappVersionCode=... -PupdateRepo=${GITHUB_REPOSITORY} --warning-mode=fail`；签名密码通过环境变量注入。
7. `apksigner verify --verbose --print-certs` 校验，复制并生成 `JiaoWen-<version>.apk`、`JiaoWen-<version>.apk.sha256`。
8. 用 `gh release create`（或已存在时 `gh release upload --clobber` + `gh release edit`）发布 Release，附 APK、SHA-256 文件与自动生成的变更说明（对比上一个版本 tag）。

### 8.3 你需要在 GitHub 仓库配置的 Actions 参数与值

进入仓库 **Settings → Secrets and variables → Actions**：

| 类型 | 名称 | 应配置的值 | 说明 |
| --- | --- | --- | --- |
| Repository secret | `ANDROID_KEYSTORE_BASE64` | 正式 release keystore 文件的 Base64 文本 | macOS：`base64 -i release/jiaowen-release.jks`；Linux：`base64 -w 0 release/jiaowen-release.jks`。工作流会自动去掉换行与空格，多行 Base64 可直接粘贴 |
| Repository secret | `ANDROID_KEYSTORE_PASSWORD` | keystore 的 store password | 与本地 `keystore.properties` 的 `storePassword` 相同 |
| Repository secret | `ANDROID_KEY_ALIAS` | 密钥别名，例如 `jiaowen` | 与 `keyAlias` 相同 |
| Repository secret | `ANDROID_KEY_PASSWORD` | 密钥密码 | 与 `keyPassword` 相同；建议与 store password 保持一致（PKCS12 默认行为） |
| 自动提供，无需配置 | `GITHUB_TOKEN` | 工作流使用 `${{ github.token }}` | 工作流已声明 `permissions: contents: write`；若组织策略限制默认令牌写权限，需在仓库/组织 Actions 设置中允许（Settings → Actions → General → Workflow permissions：Read and write permissions，或放行组织策略） |
| Repository variable | **无** | — | 工作流不需要任何 `vars.*`：更新源自动取 `github.repository`，tag 自动取 `github.ref_name`，版本由 tag 计算 |

也可用 GitHub CLI 一次性写入四个 secret（在仓库目录执行）：

```bash
# 先生成正式 keystore（见第 7 节），再执行：
base64 -i release/jiaowen-release.jks | tr -d '\n' | gh secret set ANDROID_KEYSTORE_BASE64
gh secret set ANDROID_KEYSTORE_PASSWORD
gh secret set ANDROID_KEY_ALIAS --body 'jiaowen'
gh secret set ANDROID_KEY_PASSWORD
```

不需要配置 Environment、Pages、Packages 或额外 Token。**唯一需要人工准备的是四个签名相关 secret**；`ANDROID_KEYSTORE_BASE64` 对应的 keystore 必须与未来所有版本的签名保持一致（否则已安装用户无法覆盖升级，应用内更新的签名校验也会拒绝）。

发布后的 Release 资产：

- `JiaoWen-<version>.apk`：已签名、R8 压缩的 Release 安装包；
- `JiaoWen-<version>.apk.sha256`：`sha256sum` 格式校验文件（APK 本体由 GitHub 托管）。

---

## 9. 应用内更新（更新源：GitHub Releases）

实现位置：`data/update/` + `AppViewModel` 的更新状态机 + `AboutScreen` 更新区块。

- 接口：`GET {UPDATE_API_BASE}/repos/{owner}/{repo}/releases/latest`（默认 `https://api.github.com`），请求头 `Accept: application/vnd.github+json`、`X-GitHub-Api-Version: 2022-11-28`、`User-Agent: JiaoWen-Android`。未认证请求受 GitHub 60 次/小时/IP 限制，403 且 `X-RateLimit-Remaining: 0` 时提示「GitHub API 访问频率受限，请稍后再试」。
- 资源选择：解析 `assets` 中 `name` 以 `.apk` 结尾且 `browser_download_url` 非空的资源；多个时优先 `JiaoWen` 前缀，否则取第一个 APK；忽略 `.apk.sha256` 等非 APK 资源。`digest` 为 `sha256:<64位hex>` 时作为校验摘要（旧 Release 无 `digest` 则为空，不阻塞下载）。
- 版本比较：SemVer 数值与预发布比较；`/releases/latest` 只返回最新正式版，tag 非语义化时不提示更新；debug 包版本名带 `-debug` 预发布后缀，因此同版本正式版会被视为更新（便于联调）。
- 下载：自实现 `ApkDownloader`（`HttpURLConnection`），手动跟随最多 5 次重定向，按 16 KB 缓冲读取，边下边算 SHA-256；先写 `.part`，校验通过后再替换目标文件；取消 / 异常会删除临时文件。保存到应用私有目录 `filesDir/updates/JiaoWen-<version>.apk`，通过 `FileProvider`（`${applicationId}.fileprovider`）授权给系统安装器。
- 进度：`UpdateUiState` 暴露 `status`、`info`、`bytesRead`、`totalBytes`、`progress`、`apkPath`、`message`；UI 显示百分比、进度条、`已下载 / 总大小`，可「取消下载」。
- 安装前校验：`ApkVerifier` 使用 `PackageManager.getPackageArchiveInfo(..., GET_SIGNING_CERTIFICATES)` 校验：包名等于当前包名、`longVersionCode` 大于当前 `BuildConfig.VERSION_CODE`、新包签名证书全部包含在当前应用的签名证书历史（支持密钥轮换）中。校验失败显示具体原因。
- 安装：若未获得「安装未知应用」授权，跳转 `ACTION_MANAGE_UNKNOWN_APP_SOURCES`；界面 `LifecycleResumeEffect` 在返回前台时调用 `onHostResumed()`，已授权则自动继续调起系统安装器；不会静默安装。
- 仅 debug 构建允许 `10.0.2.2` / `localhost` / `127.0.0.1` 明文 HTTP（`src/debug/res/xml/network_security_config.xml`），用于本地联调；Release 仅允许 HTTPS。

---

## 10. 权限说明

| 权限 / 能力 | 用途 | 说明 |
| --- | --- | --- |
| 陀螺仪、加速度计 | 识别摇动 / 甩动 | Android 传感器无需运行时权限；`uses-feature` 均声明 `required="false"`；任一缺失时降级手动投掷 |
| `android.permission.INTERNET` | 检查更新、下载 Release APK | 只访问配置的 GitHub API 与 Release 资源地址；不上传问题或卦历 |
| `android.permission.REQUEST_INSTALL_PACKAGES` | 调起系统安装器安装更新 | 仅响应用户点击「安装更新」，仍需系统授权与确认；无静默安装 |
| 未申请 | — | 无存储、位置、相机、麦克风、通讯录、电话、通知等权限；`allowBackup=false`，`backup_rules.xml` 与 `data_extraction_rules.xml` 排除全部数据 |

关于页逐项展示上述说明、应用名、版本号、技术栈、支持范围、掷筊规则与免责声明。

---

## 11. 测试与验证记录

验证日期：2026-12-22。环境：macOS x86_64、Oracle JDK 21.0.2、Android SDK Platform 37.2、Build-Tools 37.0.0、Gradle 9.9.4；模拟器 `vocalarm_gapi`（Android 16 / API 36，google_apis x86_64，1080×2400）。

### 11.1 自动化测试（全部实际运行通过）

| 项目 | 命令 | 结果 |
| --- | --- | --- |
| JVM 单元测试 | `./gradlew :app:testDebugUnitTest` | **72 / 72 通过**：`JiaobeiRulesTest` 16、`ShakeDetectorTest` 22、`TossGeneratorTest` 4、`SemVerTest` 6、`GitHubReleaseParserTest` 10、`GitHubReleaseClientTest` 6、`ApkDownloaderTest` 8 |
| 仪器测试 | `./gradlew :app:connectedDebugAndroidTest` | **8 / 8 通过**：`HistoryDatabaseTest` 5、`HistoryDatabaseMigrationTest` 3（真实 v1→2 迁移、v2→3 逐掩码卦象保持映射、收藏更新与新行插入） |
| Release Lint | `./gradlew :app:lintRelease` | **通过，0 error / 0 warning**（`warningsAsErrors = true`，`abortOnError = true`） |
| CI 等价构建 | `./gradlew :app:testDebugUnitTest :app:lintRelease :app:assembleRelease -PappVersionName=1.0.0 -PappVersionCode=10000 -PupdateRepo=hatim/jiao-wen --warning-mode=fail` | **BUILD SUCCESSFUL**，零编译警告；产出 `app-release.apk`（3,416,460 字节，约 3.26 MB，含参考图筊杯、Logo 与真实录音），`apksigner verify` 通过（v2 签名） |
| 工作流静态检查 | `actionlint 1.7.12 .github/workflows/release.yml`；`bash -n` 检查全部 `run` 块；Ruby YAML 解析；在临时 git 仓库用假 `gh` 模拟 Publish 步骤（首次发布与重跑幂等两条路径） | 全部通过；生成的 `release-notes.md` 字段与 `gh release create/upload/edit` 参数符合预期 |

测试亮点（对应「二进制 / 格式类解析用真实文件验证」）：

- `github_release_termux_latest.json` 是通过 GitHub Releases API 实际抓取的真实响应（termux-app v0.118.3，含 5 个 APK）；解析器正确取出 tag、名称、时间、首个 APK 资源与大小，并验证 0.118.2 → 0.118.3 可更新、1.0.0 已是最新。抓取时直连 API 被共享 IP 限流，改由 `gh-proxy.com` 代理获取原始 JSON。
- `sample_real.png` 是真实可解码 PNG（48×48）；`ApkDownloaderTest` 通过本地 HTTP 服务真实下载，断言字节一致、进度单调、SHA-256 匹配、**`ImageIO.read` 可解码且尺寸为 48×48**；同时覆盖 302 重定向、重定向过多、HTTP 404、摘要不匹配清理 `.part`、进度回调取消清理、覆盖旧文件、非法协议。
- `GitHubReleaseClientTest` 用本地 HTTP 服务验证请求路径、三个请求头、200 解析、404、403 限流、500 与连接拒绝。
- 应用内更新端到端（模拟器 + 本机限速 HTTP 服务模拟 GitHub Releases）：debug 1.0.0（10000）→ 检查到 v1.0.1 → 下载显示 14% 进度（4.9 MB / 35.4 MB）→ 下载完成并通过 SHA-256 与签名校验 → 跳转系统「Install unknown apps」授权 → 返回后自动弹出系统安装确认 → 安装成功，`dumpsys package` 显示 `versionName=1.0.1-debug`、`versionCode=10001`。真实 APK 经本地 HTTP 下载、校验并被系统安装器接受。

### 11.2 模拟器手动验证（Release 包与 debug 包）

- Release APK 安装启动正常；在 Release 包上实际完成手动投掷（阳 · 阳 · 阳 → 阳杯 / 笑杯）、写入卦历、查看详情、二次确认删除并回到空卦历，验证 R8 压缩后 UI、规则、Room 与删除链路均正常；关于页显示 `版本 1.0.0 · Build 10000`。
- 输入框：使用系统键盘输入（`adb shell input text`）验证 state-based `BasicTextField` 同步、字数计数、清空按钮与示例问题。
- 手动投掷：按钮触发 → 一对筊杯抛起、翻转、回弹落定 → 揭晓 → 自动记入卦历（来源「手动投掷」）；截图复核了精致朱漆凸背、同轮廓浅木平面杯、落地阴影与结果卡。
- 全场景解读：结果卡自动定位到卦象标题，依次展示签语、筊面、总解读、建议与 8 个分场景参考；卦历详情弹窗可滚动展示同一套内容。
- 新 Logo：桌面图标为深墨底圆形双月牙金云纹徽标；顶栏与关于页 hero 使用同一 Logo，截图复核清晰无裁切。
- 结果保存图片：在结果卡点击「保存图片」进入预览弹窗（同一套 ResultCard，隐藏操作按钮），点击「保存到相册」后通过 MediaStore 写入 `Pictures/JiaoWen/jiaowen_<时间戳>.png`；实测保存 1080×2046、约 409 KB 的 PNG，`adb pull` 后确认包含完整 8 个分场景、无操作按钮、无透明黑边；卦历详情底部下载图标也打开同一预览。
- 摇动投掷：模拟器控制台注入真实陀螺仪 + 加速度计脉冲（`adb emu sensor set gyroscope 5:0:0` 与 `acceleration 0:0:18`，随后复位），成功触发一对筊杯投掷并记录来源「摇动投掷」。
- 方向门控：`ShakeDetector` 仅接受屏幕竖向分量，要求竖向加速度 / 角速度达到阈值且至少为水平分量的 1.5 倍；单测覆盖左右晃动、前后晃动、水平占优的对角晃动均不触发，竖向占优与横屏轴换算可触发。模拟器端到端复核：注入 `acceleration 18:0:9.8` + `gyroscope 0:5:0`（左右晃动）后界面保持未投掷；随后注入 `acceleration 0:18:9.8` + `gyroscope 5:0:0`（上下晃动）成功触发并落定为「阴 · 阴」。
- 分享：系统分享面板（ChooserActivity）打开并显示卦象文本预览。
- 音效：三个 WAV 资源随 APK 打包；SoundPool 加载、抛起 / 落地 / 圣杯轻鸣的调用链在投掷流程中未报错。验证用模拟器以 `-no-audio` 启动，未做实际听音评估。
- 卦历：空状态、列表、筛选条展示、详情弹窗、单条删除二次确认及删除后回到空状态均已实际点击验证；收藏星标、筛选切换、清空全部确认弹窗仅做代码检查，未逐项点击。
- 主题：四套主题切换即时生效；切到青岚后强杀重启仍为青岚；墨夜下卦历、关于页对比度正常。
- 应用更新错误态：Release 包在模拟器上访问真实 `https://api.github.com/repos/hatim/jiao-wen/releases/latest` 时因共享出口 IP 限流返回 403，界面正确显示「GitHub API 访问频率受限，请稍后再试」与「重新检查」按钮。

### 11.3 尚未在真实环境验证的部分（如实标注）

- **GitHub Actions 真实运行已验证**：`v1.0.0` / `v1.0.1` / `v1.0.2` 均触发成功并发布 Release；最新 `v1.0.2`（run `50977974623`）仍不含本次精致杯身、新 Logo 与全场景解读，需推送新提交并打 `v1.0.3`。
- **生产 keystore**：GitHub Actions 已使用你配置的四个签名 Secret 成功发布 v1.0.0；本地复验仍使用临时测试 keystore（`/tmp/jiaowen-release.jks`，别名 `jiaowen`），勿用于正式发布。
- **真实物理手机的摇动检测未验证**：传感器路径通过算法单测（合成时序）与模拟器虚拟传感器注入验证；不同手机传感器噪声与实际甩动力度可能需要微调 `ShakeConfig` 阈值。
- **无传感器设备的降级界面未在真实无传感器设备上验证**：手动按钮路径已实测，`SensorAvailability.Unavailable` 分支由代码审查与类型约束保证；模拟器具备传感器，无法自然进入该分支。
- **真实仓库的更新成功路径未在线验证**：`hatim/jiao-wen` 尚未发布真实 Release，且直连 GitHub API 受共享 IP 限流；成功路径由真实 API 响应 fixture + 本地模拟服务 + 真实 APK 安装全流程验证。
- **横屏 / 平板布局**：已移除方向锁定、界面可滚动，但只在 1080×2400 竖屏模拟器上验证，未做横屏与平板截图验证。
- **部分次要交互未逐项点击**：更新页「取消下载」按钮、卦历收藏星标与筛选切换、清空全部确认弹窗未在模拟器上实际点击；其中下载取消的底层清理有单测覆盖。

---

## 12. 许可与致谢

本项目为原创实现；未打包任何第三方字体、图片或图标资源（应用图标与全部界面图标均为代码 / VectorDrawable 自绘）。筊杯与掷筊习俗属于民间传统文化，本应用仅作文化体验与娱乐用途。
