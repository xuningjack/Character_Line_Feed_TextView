# 逐字换行

中英文混排时，系统文本会把行尾放不下的**整个英文单词**挪到下一行，行末留下大段空白。这个项目按**字符簇**断行：一个英文字母放不下就换行，单词可以从中间断开。表情符号、国旗、肤色修饰符和零宽连接序列仍作为一整簇，不会被拆开。

同一段文字的两种排法（Android 17 模拟器，字号 20sp）：

逐字换行把 `comeonbaby` 断成 `comeo` / `nbaby`，系统换行则把整个单词挪到下一行。

![固定栏宽对比](image/running_top.png)

原示例铺满栏宽时，绿色区域从 `xu` / `nignjackisverygood`、`com` / `e on baby` 中间断开；蓝色区域保持英文单词完整。换行符会拉开段间距，家庭表情、国旗和肤色修饰符保持一整簇，超长英文仍从中间断开。

![原示例、段间距和表情簇](image/running_bottom.png)

2014 年自定义 `TextView` 的对照图留在这里：

![2014 年自定义 TextView 与系统 TextView](image/finalPic.jpg)

## 架构

界面只负责测量和绘制。断行规则在纯 Kotlin 里，不依赖 Android 版本，单元测试在 JVM 上运行。

```mermaid
flowchart TB
    subgraph ui [界面 Jetpack Compose]
        Screen[CharacterLineFeedScreen]
        Wrap[CharacterWrapText]
        System[Text 系统断行]
    end
    subgraph domain [纯 Kotlin]
        Seg[GraphemeSegmenter]
        Break[CharacterLineBreaker]
    end
    Screen --> Wrap
    Screen --> System
    Wrap --> Seg
    Wrap --> Break
```

| 层 | 代码 | 职责 |
| --- | --- | --- |
| 界面 | `ui/CharacterLineFeedScreen.kt` | 对照页：固定 168dp 栏、原示例、段间距、表情簇，字号可调 |
| 绘制 | `ui/CharacterWrapText.kt` | 用 `SubcomposeLayout` 测量每个字符簇的宽度，再按行放置 |
| 分簇 | `domain/GraphemeSegmenter.kt` | 按码点切分。合并组合音标、变体选择符、肤色、键帽、区域指示符对，以及 ZWJ 序列 |
| 断行 | `domain/CharacterLineBreaker.kt` | 当前行放不下下一个簇就换行。簇比整行还宽时单独占一行。`\n`、`\r`、`\r\n` 结束一段 |

不使用 `BreakIterator`。它走系统 ICU，Android 7 和 Android 17 对 ZWJ 表情的切分不一致。自写分簇后，同一段文字在主流版本上的断行边界相同。

高亮范围按 UTF-16 下标重叠到字符簇上，所以一个英文单词被拆到两行时，背景色会跟着断开，对应原来 `BackgroundColorSpan` 的效果。从右到左布局用 `placeRelative`，第一簇靠行的起始边。

## 兼容范围

数据是 2026 年 10 月 19 日 Android Studio 发布的 Google Play 活跃设备占比（7 日窗口）。Android 16 是占比最高的版本。

| 版本 | API | 活跃设备占比 |
| --- | --- | --- |
| Android 17 | 37 | 1.0% |
| Android 16 | 36 | 25.4% |
| Android 15 | 35 | 14.7% |
| Android 14 | 34 | 15.3% |
| Android 13 | 33 | 11.8% |
| Android 12 | 31 | 9.6% |
| Android 11 | 30 | 10.5% |
| Android 10 | 29 | 5.7% |
| Android 9 | 28 | 3.1% |
| Android 8.1 | 27 | 1.5% |
| Android 8.0 | 26 | 0.5% |
| Android 7.1 | 25 | 0.2% |
| Android 7.0 | 24 | 0.2% |
| Android 6 及更早 | 23 及以下 | 约 0.5% |

因此：

- `minSdk` 24（Android 7.0）。覆盖上表除约 0.5% 以外的设备，也就是 2026 年仍在使用的主流原生系统，以及占比已经很小但仍能安装的 Android 7。
- `targetSdk` 36（Android 16）。满足 2026 年 8 月 31 日起 Google Play 对应用更新的目标版本要求，并在 Android 17 上按兼容模式运行。
- `compileSdk` 37.2。Compose BOM `2026.12.00` 需要用 API 37 编译。

针对这些版本打开的行为：

- 全屏绘制到系统栏后面，`Scaffold` 用系统栏 insets 留出状态栏和导航栏。
- 打开预测性返回（`enableOnBackInvokedCallback`）。
- 不锁定方向。Android 16 在大屏上会忽略方向锁定，内容用滚动列，并在宽屏上把栏宽限制在 560dp。
- 字号用 sp，跟随系统字体缩放；栏宽用 dp。
- 没有 native 库，不受 16 KB 页大小影响。

## 运行

用 Android Studio 打开工程，或：

```bash
# local.properties 里设置 sdk.dir
./gradlew :app:testDebugUnitTest
./gradlew :app:installDebug
```

JDK 17 或 21。应用 id 是 `com.example.mtextview`。截图来自 API 37 的模拟器，密度 420，分辨率 1080×2424，系统字号 1.0。
