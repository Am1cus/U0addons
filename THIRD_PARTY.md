# U0addons 第三方来源档案

## 构建工具与运行依赖

| 来源 | 版本 | 许可 | 用途 |
| --- | --- | --- | --- |
| [Minecraft](https://www.minecraft.net/eula) | 26.3 | Minecraft EULA | 外部游戏环境 |
| [Fabric Loader](https://github.com/FabricMC/fabric-loader) | 0.20.1 | Apache-2.0 | 外部加载器 |
| [Fabric API](https://github.com/FabricMC/fabric) | 0.165.0+26.3 | Apache-2.0 | 外部依赖，注册按键、客户端 tick 事件和 HUD 渲染回调 |
| [LWJGL SDL](https://github.com/LWJGL/lwjgl3) | 3.4.3 | BSD-3-Clause，SDL 使用 zlib 许可 | Minecraft 26.3 自带的本地文件选择接口，无额外嵌入 |
| [Fabric Loom](https://github.com/FabricMC/fabric-loom) | 1.19.4 | MIT | 构建插件 |
| [Gradle](https://github.com/gradle/gradle/tree/v9.8.0) | 9.8.0 | Apache-2.0 | Wrapper 由 Gradle 生成，随仓库提供 |

以上组件均不嵌入模组 JAR。组合分发说明见 [NOTICE](src/main/resources/META-INF/skyblocker/NOTICE)。

## 移植源码与素材

每次引入或更新时按以下格式登记，保留历史来源。

- 功能、上游作者与仓库：
- 完整提交 SHA、文件永久链接与本地路径：
- 源码及素材许可、版权声明、NOTICE 和分发义务：
- 本地改动与新增依赖：
- 审查记录链接、结论和日期：

## 0.3.0 可选运行依赖

[Noamm9 / NoammAddons 1.3.7](https://github.com/Noamm9/NoammAddons/releases/tag/1.3.7)，[CC0-1.0](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/LICENSE)。2026-12-13 核对 26.3 两个官方构建的接口及附件摘要。编译使用 clientCompileOnly，运行时由玩家单独安装 NA 及其依赖 Fabric Language Kotlin。未移植代码、数据或素材，不嵌入其 JAR。见[接口来源](docs/0.3.0/research.md)与[正式验收](docs/0.3.0/verification.md)。

| 附件 | SHA-256 |
| --- | --- |
| NoammAddons-1.3.7-26.3-legit.jar | `708687918b14a46ad6673af45f375d2f3ee31c3abed4995ab6287272841c5d62` |
| NoammAddons-1.3.7-26.3-cheat.jar | `0b70e1d24b5e8ff5a9dada68920cd633988e523ccb855673b8180dce95bd844b` |

## 0.4.0-dev · Skyblocker GUI

2026-12-19 固定 [SkyblockerMod/Skyblocker](https://github.com/SkyblockerMod/Skyblocker) 6.12.0-beta.2，Minecraft 26.3，提交 `67c8eccaa6a63a6712470ea4f3626f93e45ec2b3`。依据[作者与许可声明](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/resources/fabric.mod.json)及 [LGPL 正文](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/LICENSE)按 LGPL-3.0-or-later 保留移植部分。JAR 的 META-INF/skyblocker 包含作者、贡献者、改动说明、LGPL 与 GPL 全文。所选仓库内 PNG 和 mcmeta 沿用仓库许可，未发现单独许可或额外 NOTICE。外部 NEU 资源、第三方兼容层和上游依赖均未复制。未执行上游构建。

本地 Java 位于 `src/client/java/dev/u0addons/feature/skyblock/`。以下是直接提取或参照的文件。

- 生命、魔力、速度、防御共用 StatusBar 绘制和 StatWidget 布局，移除上游编辑器、状态条替换和自定义渲染管线，描边改为原版文字多次绘制。[StatusBar](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/skyblock/fancybars/StatusBar.java)、[StatusBarType](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/skyblock/fancybars/StatusBarType.java)、[FancyStatusBars](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/skyblock/fancybars/FancyStatusBars.java)、[BarPositioner](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/skyblock/fancybars/BarPositioner.java)、[GuiHelper](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/utils/render/GuiHelper.java)、[UIAndVisualsConfig](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/config/configs/UIAndVisualsConfig.java)。

- Stats 和 SkyBlock 只读 Action Bar 与 Tab，排除预测及消息过滤。[StatusBarTracker](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/skyblock/StatusBarTracker.java)、[SkyBlockIcons](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/utils/SkyBlockIcons.java)、[DungeonsTabPlaceholder](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/skyblock/tabhud/config/DungeonsTabPlaceholder.java)。

- GardenPlots 移植格序、背景、悬停和菜单槽位解析，改为左置，只读，无历史存储或指令。[GardenPlots](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/skyblock/garden/GardenPlots.java)、[GardenPlotsWidget](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/skyblock/garden/GardenPlotsWidget.java)、[FarmingConfig](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/config/configs/FarmingConfig.java)。

本地资源位于 `src/main/resources/assets/u0addons/textures/gui/`，以下文件内容未变。

- [garden_plots.png](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/resources/assets/skyblocker/textures/gui/garden_plots.png)
- [sprites/bars/bar_back.png](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/resources/assets/skyblocker/textures/gui/sprites/bars/bar_back.png)
- [sprites/bars/bar_back.png.mcmeta](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/resources/assets/skyblocker/textures/gui/sprites/bars/bar_back.png.mcmeta)
- [sprites/bars/bar_fill.png](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/resources/assets/skyblocker/textures/gui/sprites/bars/bar_fill.png)
- [sprites/bars/bar_fill.png.mcmeta](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/resources/assets/skyblocker/textures/gui/sprites/bars/bar_fill.png.mcmeta)
- [sprites/bars/icons/defense.png](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/resources/assets/skyblocker/textures/gui/sprites/bars/icons/defense.png)
- [sprites/bars/icons/health.png](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/resources/assets/skyblocker/textures/gui/sprites/bars/icons/health.png)
- [sprites/bars/icons/health_poison.png](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/resources/assets/skyblocker/textures/gui/sprites/bars/icons/health_poison.png)
- [sprites/bars/icons/health_wither.png](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/resources/assets/skyblocker/textures/gui/sprites/bars/icons/health_wither.png)
- [sprites/bars/icons/intelligence.png](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/resources/assets/skyblocker/textures/gui/sprites/bars/icons/intelligence.png)
- [sprites/bars/icons/speed.png](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/resources/assets/skyblocker/textures/gui/sprites/bars/icons/speed.png)

正式版配套 build/distributions 下的 u0addons-0.4.0-sources.zip，含修改源码、资源、构建文件和 Wrapper。使用 Java 25 执行 `./gradlew clean build` 可重建。保留对移植部分的修改、替换及调试权利。对应源码与 JAR 在同一发布页提供。审查见 ISSUES.md 的 U0-017、U0-018。

### U0-020 中转连接修复

2026-12-19 对照同一版本 [Utils.isConnectedToHypixel](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/utils/Utils.java#L341-L345) 的服务器品牌判断。SkyBlock.java 另检查当前侧栏和资源管理器中属性图标是否存在，不复制服务器资源包、不新增通信或依赖。

### U0-020 / U0-021 位置与 HUD 去重

2026-12-19 参考同一提交的 [位置事件](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/utils/Utils.java#L297-L306)、[模式切换](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/utils/Utils.java#L516-L535)、[原版层替换](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/skyblock/fancybars/FancyStatusBars.java#L87-L124)和[动作栏分段](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/skyblock/StatusBarTracker.java#L172-L227)。StatusDisplay 保留上游许可。OverlayDisplay 仅作用于渲染，不改写接收事件。

LocationFeed 可选适配已安装的 [HypixelDev FabricModAPI](https://github.com/HypixelDev/FabricModAPI) 1.0.2+build.1+mc26.1，MIT。核对本机 skyblock-api 4.3.1 内嵌的 Fabric API 桥接包 SHA-256 为 `0cea593ef5ef7d8b5d0b6e9c215823a8bd14784419325fe226f0af44376aacdf`。仅注册本地回调，不主动订阅，不移植、下载或分发其代码和资源。

### Garden 二次移植 · 2026-12-19
继续使用前述 67c8eccaa6a63a6712470ea4f3626f93e45ec2b3 的 GardenPlots、GardenPlotsWidget，以及 [ItemButtonWidget](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/utils/render/gui/ItemButtonWidget.java)、[FarmingConfig](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/config/configs/FarmingConfig.java)。沿用 LGPL-3.0-or-later。图标取原版物品或已显示菜单副本，无 NEU 仓库、远程资源或新增依赖。

2026-12-20 补充核对。PlotCommands 采用 [MessageScheduler](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/java/de/hysky/skyblocker/utils/scheduler/MessageScheduler.java) 的 200 ms 冷却和先进先出逻辑，仅接受面板手动操作，离开会话清空。GardenPlotsWidget 直接复用渲染段及 ItemButtonWidget，沿用[英文](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/resources/assets/skyblocker/lang/en_us.json)和[中文](https://github.com/SkyblockerMod/Skyblocker/blob/67c8eccaa6a63a6712470ea4f3626f93e45ec2b3/src/main/resources/assets/skyblocker/lang/zh_cn.json)地块词条，切换命名空间。PlotBook 仅保存显示所需物品组件，使用本项目配置存储。可选读取本机 skyblock-api 4.3.1（MIT）的 ProfileAPI.getProfileUuid()，不内嵌该依赖。上游 NEU 的 Moonflower 用原版蓝花美耳草图标代替。

0.4.0 模组图标由 OpenAI 图像生成工具为本项目生成，缩放为 256×256 PNG，未使用上游标志。

## 0.5.0 · Quick Navigation

2026-12-20 固定 Skyblocker 6.12.0-beta.2 / Minecraft 26.3 最新 HEAD `6549062cd4427d9ceef6fecc7010c6296c14f295`。对照原 67c8ecc，QuickNav 源文件未变，ItemRepository 增加宠物同 ID 排序。沿用 [LGPL-3.0-or-later](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/LICENSE) 和[作者声明](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/resources/fabric.mod.json)。修改日期和许可随源码、META-INF/skyblocker 的 NOTICE、COPYING、COPYING.LESSER 提供。发布包随附完整可修改工程 u0addons-0.5.0-sources.zip。

本地路径以 src/client/java/dev/u0addons 为根。以下链接均指向本次固定版本。

- feature/nav 下的默认值、组件解析和按钮。保留标签尺寸、动画、确认、标题匹配和资源包回退，新增自由布局。[QuickNav](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/java/de/hysky/skyblocker/skyblock/quicknav/QuickNav.java)、[QuickNavButton](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/java/de/hysky/skyblocker/skyblock/quicknav/QuickNavButton.java)、[QuickNavConfirmationButton](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/java/de/hysky/skyblocker/skyblock/quicknav/QuickNavConfirmationButton.java)、[QuickNavigationConfig](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/java/de/hysky/skyblocker/config/configs/QuickNavigationConfig.java)、[ItemStackComponentizationFixer](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/java/de/hysky/skyblocker/utils/datafixer/ItemStackComponentizationFixer.java)、[FallbackedTexture](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/java/de/hysky/skyblocker/utils/render/texture/FallbackedTexture.java)。
- mixin/NavLayers 和 ContainerBounds。只读取位置，初始化和点击采用 Fabric 事件，保留 Catharsis 接口。[QuickNavMixin](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/java/de/hysky/skyblocker/mixins/QuickNavMixin.java)、[QuickNavScreenMixin](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/java/de/hysky/skyblocker/mixins/QuickNavScreenMixin.java)、[AbstractContainerScreenAccessor](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/java/de/hysky/skyblocker/mixins/accessors/AbstractContainerScreenAccessor.java)、[CatharsisCompatibility](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/java/de/hysky/skyblocker/compatibility/CatharsisCompatibility.java)。
- ui/NavForm、NavPicker 与 tools/nav_icons.py。用本项目配置界面和离线索引接入选择器。[QuickNavigationCategory](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/java/de/hysky/skyblocker/config/categories/QuickNavigationCategory.java)、[ItemSelectionPopup](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/java/de/hysky/skyblocker/utils/render/gui/ItemSelectionPopup.java)、[AbstractSelectionPopup](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/java/de/hysky/skyblocker/utils/render/gui/AbstractSelectionPopup.java)、[ItemRepository](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/java/de/hysky/skyblocker/skyblock/itemlist/ItemRepository.java)、[ItemStackBuilder](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/java/de/hysky/skyblocker/skyblock/itemlist/ItemStackBuilder.java)、[StackOverlays](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/java/de/hysky/skyblocker/skyblock/itemlist/StackOverlays.java)。
- feature/skyblock/PlotCommands 共用冷却、手动队列与会话检查，未引入通用任务调度或聊天发送。[MessageScheduler](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/java/de/hysky/skyblocker/utils/scheduler/MessageScheduler.java)、[Scheduler](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/java/de/hysky/skyblocker/utils/scheduler/Scheduler.java)。

确认提示移植自[英文](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/resources/assets/skyblocker/lang/en_us.json)和[中文](https://github.com/SkyblockerMod/Skyblocker/blob/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/resources/assets/skyblocker/lang/zh_cn.json)。上游没有独立 quick_nav PNG。优先查 skyblocker:quick_nav，回退到原版创造栏 28 个 GUI sprite。未复制原版贴图。

[NotEnoughUpdates-REPO](https://github.com/NotEnoughUpdates/NotEnoughUpdates-REPO/tree/0e4d84e0223097ffebea99f6d04aae0c9f0bf0dd) 固定 0e4d84e0223097ffebea99f6d04aae0c9f0bf0dd，[MIT](https://github.com/NotEnoughUpdates/NotEnoughUpdates-REPO/blob/0e4d84e0223097ffebea99f6d04aae0c9f0bf0dd/LICENSE)，Copyright (c) 2020 Moulberry，全文见 META-INF/NEU-LICENSE。使用 items、itemsOverlay、constants/petnums.json 和上述 ItemSelectionPopup 的 39 个菜单材质引用。执行 `python3 tools/nav_icons.py /path/to/NEU /path/to/Skyblocker` 可重建 assets/u0addons/nav.json.gz。索引含物品、显示名、ID 和显示组件，头颅按原 URL 统一编码，材质由游戏加载。未打包皮肤图片、上游模组、Dandelion、JGit 或 NEU 运行库。详见[验证记录](docs/0.5.0/verification.md)。

## 0.5.0 后续 · 设置界面设计调研

2026-12-20 核对以下源码。仅参考设计与算法，未复制源码、字体、图标或着色器，未添加运行依赖。

| 项目和固定源码 | 许可及适配结论 |
| --- | --- |
| macosui/macos_ui · [开关](https://github.com/macosui/macos_ui/blob/dec19cf6960721f80165ead6c9c19594030b292f/lib/src/buttons/switch.dart) · [侧栏](https://github.com/macosui/macos_ui/blob/dec19cf6960721f80165ead6c9c19594030b292f/lib/src/layout/sidebar/sidebar.dart) | MIT，2026 年仍在维护。Flutter/Dart 组件。参考侧栏最小宽度、滑钮和轨道颜色共用进度，在 Panel 中用原版控件实现。 |
| motiondivision/motion · [spring.ts](https://github.com/motiondivision/motion/blob/95c12c662dafdc03a923567d930a132b33e585f4/packages/motion-dom/src/animation/generators/spring.ts) | MIT，2026 年仍在维护。TypeScript 动画库。Motion 按临界阻尼方程的解析解更新位置和速度，独立实现 Java 时钟及反向过渡。 |
| Motschen/Blur · [MixinOptions](https://github.com/Motschen/Blur/blob/7f57397e5dd2c00d3a129bfcb4cd0bb3c9585c93/src/main/java/eu/midnightdust/blur/mixin/MixinOptions.java) · [26.3 Fabric](https://github.com/Motschen/Blur/blob/7f57397e5dd2c00d3a129bfcb4cd0bb3c9585c93/versions/26.3-fabric/gradle.properties) | MIT，同版 Fabric 支持。参考原版半径随进度变化的方案。Appearance 只设置当前 GUI 帧的渲染状态，未引入上游 Mixin、配置库或其他依赖。 |

参考 Apple HIG [Materials](https://developer.apple.com/design/human-interface-guidelines/materials) 和 [Sidebars](https://developer.apple.com/design/human-interface-guidelines/sidebars)。settings 目录的图标与九宫格遮罩由本项目用几何路径绘制。字体、GUI 图集和六遍横纵盒式模糊使用玩家本机 Minecraft 26.3 运行资源。既有导航预览沿用上文 0.5.0 来源。
