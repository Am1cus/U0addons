# U0addons

<img src="src/main/resources/assets/u0addons/icon.png" alt="U0addons" width="96">

Minecraft 26.3 的 Fabric 客户端视觉模组，面向 Hypixel SkyBlock。安装时需同时安装 Fabric API 0.165.0+26.3。

## [0.6.0 正式版](https://github.com/Am1cus/U0addons/releases/tag/v0.6.0)

进入世界按 **U → 外观**，可分别开关菜单动画和动态模糊，调整速度、模糊强度、不透明度和强调色。外观单独保存，恢复默认不会重置 HUD 配色。升级时移除旧版 U0addons JAR，保留原配置文件。

![设置菜单](docs/settings/menu.png)

本版统一了设置菜单、HUD 编辑工具条、自定义按钮与物品选择器的外观。模糊使用 Minecraft 原版全屏后处理。[查看外观选项](docs/settings/appearance.png) · [本地验收](docs/settings/verification.md)

## [0.5.0 正式版](https://github.com/Am1cus/U0addons/releases/tag/v0.5.0)

进入世界，按 **U → 导航**。Quick Navigation 和 Custom Buttons 分别开启，初始均关闭。非创造模式下，前者在 SkyBlock 容器显示上下各七个标签，后者仅在背包显示。无需安装 Skyblocker 或 NA。继续使用位置事件和中转侧栏识别。

- **快速导航**　点击预览中的标签，设置启用、双击、物品 ID、数量、组件、完整菜单标题正则、Tooltip（纯文字或 JSON）和一条以 / 开头的指令。Home、Garden、Hub、Dungeons Hub 默认在 1 秒内再点一次确认。单项和整组均可复位。
- **自定义按钮**　添加后点名称编辑。选择图标或文字、偏移和尺寸，文字颜色用 #RRGGBB。点「应用」返回草稿，再点「保存」。列表支持复制、删除、排序、滚轮和滚动条。原版物品可填 minecraft:wheat，组件可填 []，也可搜索 SkyBlock 物品或填带 profile 的头颅组件。
- **物品栏按钮编辑器**　左拖、滚轮缩放、右键编辑。X 向右、Y 向下，从背包锚点量到按钮左上角。新增按钮默认以右上角为锚点，旧配置保留原锚点。红框表示越界或冲突。游戏内冲突时优先原版、Garden、固定标签，再按自定义列表顺序显示。配方书和状态效果可能占用额外位置。Esc 取消未保存的草稿。
- **实际点击会发指令**　空手左键点击，使用原版 sendCommand。新增按钮默认不关屏，旧配置保留关屏行为。与 Garden 共用大于 200 ms 的发送间隔。普通导航动作在排队期间换屏会取消。没有循环或批量执行。Hypixel 未明确认可这种快捷操作，详见[本地验证及差异](docs/0.5.0/verification.md)。

## [0.4.0 正式版](https://github.com/Am1cus/U0addons/releases/tag/v0.4.0)

按 U → 属性，分别启用 Health、Mana、Speed、Defense。按 U → 花园 → Garden Plots 开启地块面板。五项默认关闭，无需安装 Skyblocker。设置过多时右侧显示进度条，可用滚轮、点击轨道或拖动滑块浏览。HUD 布局中拖动会解除快捷栏定位，右键重置。自定义 Health 有值时隐藏红心，Mana 有值时隐藏饱食度。动作栏只隐藏已替代的生命、魔力和防御，保留技能消耗、回血和其他提示。关掉对应开关、缺值或离开 SkyBlock 时恢复原版。

- 优先使用已安装的 Hypixel Mod API 收到的位置事件，不额外请求。没有事件时要求 SKYBLOCK 侧栏，同时检查 Hypixel 域名、服务器品牌或已加载的 SkyBlock 属性图标资源，支持中转连接。生命、魔力和防御跟随动作栏，缺项即隐藏。速度使用 Tab 中的 Speed 行，无需按住 Tab。满条刻度默认 400，表示绘图比例，不代表角色上限。支持图标和文字位置、填充方向、颜色、宽度、缩放、生命与魔力上限及溢出、三种魔力叠加模式。

### Garden Plots

在 Garden 启用后，先打开 Desk 中的 **Configure Plots**，等地块加载完成再关闭。打开背包即可看到地块。首次没有数据时只显示谷仓和三个按钮。改名、解锁或更换作物后再次打开 Configure Plots 刷新。

- 左键地块或谷仓执行 `/plottp <名称>` 或 `/plottp barn`。可选「传送后关屏」，默认不关。右键已识别的地块选择图标，屏障恢复默认。
- 底部书、末影之眼和床分别发送 `/desk`、`/warp garden`、`/setspawn`。**床会改变出生点**。每次手动点击产生一条命令，间隔不足时按顺序排队。离开 Garden、切档、换世界或关闭模块会清空队列。
- 拖动标题移动，Shift + 右键标题复位，悬停标题查看侧栏地区。配方书展开或鼠标携物时隐藏。Tab 显示 `Plots:` 时每 3 秒更新虫害红框。
- 优先读取已安装 skyblock-api 的档案 UUID，亦可在当前 Garden 手动输入 `/profileid`。已知档案写入 `config/u0addons/garden/<UUID>.properties`，否则只在本次 Garden 会话保留。不会自动发送档案查询。

**升级提醒** 从早期只读测试版升级会保留 Garden 开关。点击会发送命令，关闭背包不清空队列，床按钮可能在传送后才执行。Hypixel 未明确认可这些操作、虫害提示或水房归因。实服发包对照未完成。见[验证记录](docs/0.4.0/verification.md)和[上游许可](THIRD_PARTY.md)。

## Puzzle Skipped Detector

0.3.0 已内置水房提醒。单独安装 [NoammAddons 1.3.7](https://github.com/Noamm9/NoammAddons/releases/tag/1.3.7) 的 26.3 构建和 Fabric Language Kotlin 1.14.2+kotlin.2.4.21 或兼容新版，按 **U → 地牢 → Puzzle Skipped → 启用**。未安装 NA 或版本不匹配时，此开关不可用，其他功能照常使用。

检测器默认关闭。队友离开已清完的水房分支，或在水房连续采样满 5 秒后离开，且水房仍未完成时，显示本地聊天提醒。仅支持能关联到存活实体的队友。远距离、延迟及地图不完整会影响判定。Hypixel 未明确允许自动归因。详见[发布说明及风险](docs/0.3.0/release.md)。

## HUD 菜单

进入世界后按 U 打开菜单。可在「选项 → 控制 → 按键绑定 → U0addons」修改快捷键。单人游戏不暂停。按 / 搜索名称和说明，点星标收藏，窄屏用「列表」返回。Esc 逐层退出。其余四个地牢条目只有说明。

Current Mask 默认在所有世界显示自己的头盔图标和原版名称。空槽或隐藏 HUD 时不显示。可选图标、名称或两者，调整缩放、强调色和底色。色板支持输入 #RRGGBB。菜单使用钻石头盔作为样例。

选择「HUD 布局」后左键拖动，滚轮缩放（50%–200%），右键恢复命中组件的默认位置和缩放，Esc 保存返回。空槽及关闭状态仍可用样例定位。位置按剩余可用空间比例保存。

选择「菜单背景」后选择或拖入 PNG、JPG，可切换铺满裁切和完整显示，调整暗度。「应用」保存，Esc 取消，「恢复默认」后应用可切回游戏画面。图片副本保存在 `config/u0addons/background-a.png` 与 `background-b.png`，交替写入。恢复默认不会删除这些副本。背景不会覆盖游戏或布局编辑器。

配置继续使用 `config/u0addons-hud.properties`。0.1.0 旧键无需转换。若整个文件无法读取，先备份并修复损坏内容再重启，模组不会覆盖读取失败的文件。

## 本地开发

使用 Java 25、Fabric Loader 0.20.1 和仓库自带的 Gradle Wrapper。将 JAVA_HOME 指向 Java 25，IDE 中的 Gradle JVM 也选用 Java 25。

```sh
./gradlew clean build
./gradlew runClient
```

构建产物位于 `build/libs/u0addons-0.6.0.jar`。启动开发客户端后在 `run/logs/latest.log` 中搜索 `U0addons client initialized`。首次运行需下载游戏资源。

构建包含 `checkClientModel`，检查配置兼容、异常写入、收藏、占位项和多组件布局、属性解析、地块映射。测试类不打包。测试会故意构造写入失败及非法转义，相关两条警告为预期结果。

首次构建会从 GitHub 获取 NA 1.3.7 的 26.3 legit 编译依赖并校验 SHA-256。也可用 `./gradlew clean build -PnaJar=/本地路径/NA.jar` 指定任一受支持的官方构建。NA 不随包分发，运行时需单独安装。见[0.3.0 验收](docs/0.3.0/verification.md)。

## 开发与审查

- [路线图](ROADMAP.md) · [问题记录](ISSUES.md) · [0.2.0 验收](docs/0.2.0/verification.md)

- [开发约定](AGENTS.md)
- [功能边界和提交前自检](REMINDS.md)
- [第三方来源档案](THIRD_PARTY.md)
