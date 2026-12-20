# 0.4.0-dev 本地验收 · 2026-12-19

基线 6b03403，分支 codex/skyblocker-gui。macOS Apple M2，JBR 25.0.2，Minecraft 26.3，Fabric Loader 0.20.1，Fabric API 0.165.0+26.3。仅供本地测试。审查人为主 Agent 和独立安全 Agent，源码 A、B 分别核对 HUD 与 Garden。许可、原始文件与改动见 [THIRD_PARTY.md](../../THIRD_PARTY.md)。

## 规则及逐项审查

依据 [Allowed Modifications](https://support.hypixel.net/hc/en-us/articles/6472550754962-Hypixel-Allowed-Modifications) 的 Cosmetic HUD、自动化与通信限制以及 [SkyBlock Rules](https://support.hypixel.net/hc/en-us/articles/4508088842898-Hypixel-SkyBlock-Rules)。可见自身信息重排进入本地验证，不能据此认定官方批准。五项均默认关闭。

|功能|原版可见来源与变化|结论|
|---|---|---|
|Health|Action Bar 有效时读取当前值和上限，仅超出部分按金色绘制，保留中毒和凋零图标|静态通过，未估算低血吸收或 Rift 换算|
|Mana|同一消息的魔力、上限和 ʬ 溢出，保留三种叠加模式|静态通过，不估算耗蓝、回蓝|
|Defense|同一消息中 ❈ 数字，按上游 D/(D+100) 绘制|静态通过，缺失即隐藏|
|Speed|原版 Tab 列出的 Speed，排除 Attack Speed，按绘图刻度填充|静态通过，真实格式待测，不推断宠物上限|
|Garden Plots|背包左侧仅固定编号、谷仓及当前区域原文。Configure Plots 在屏期间读取 5×5 可见槽位副本，显示图标与悬停名称|只读部分进入本地测试。跨屏名称、害虫和位置映射待核实。传送、关屏和按钮拒绝|

26.3 字节码显示 Hud.extractOverlayMessage 检查 overlayMessageString 和 overlayMessageTime。HudAccess 为两个 getter，每个启用的动作栏组件每次绘制各读一次。PlayerTabOverlay.getPlayerInfos 排序并限制 80 行，TabAccess 仅调用原方法，Speed 每次绘制一次，Garden 仅侧栏不足时调用。侧栏优先队伍颜色目标，再回退 SIDEBAR。两处 Mixin 均无注入、取消或返回值替换。

沿用客户端单个 HUD 回调，ScreenEvents.AFTER_INIT 为匹配界面注册 afterExtract。无交互监听、后台任务、网络 API 或对真实槽位的写入。光标拿起物品时隐藏，面板不接管原版背包外点击。上游 onClick 会消费点击、可选关屏并向调度器提交指令，未发现必须双发的依据。未复制调度器。

## 构建与实测

- `./gradlew clean build` 通过。ModelCheck 覆盖色码、千分位、溢出、私用字符、花费、上限为零、攻击速度排除、地块映射、开关及旧配置。原有写入失败和非法转义警告来自负测。两种 NA 类路径的成品检查、地牢回放通过。
- 成品 SHA-256 为 `9d0a93df7f35514932dd9919d35d3a0ecdeccbf7c431c8e84ddd89ff6ef088d1`。检查清单、两处 Mixin、9 张 PNG、九宫格元数据和许可，未嵌套 JAR、NA、测试入口或指令调度器。新增类常量池未发现发命令、设置动作栏、写槽、关屏或模拟点击调用。
- 在临时工程副本执行 runClient，复制单人存档。首次测试从标题界面强开编辑器，CurrentMask 创建头盔时物品组件未绑定。改为进入世界后打开，正常。最终测试保留真实编辑器、背包及渲染回调，仅测试副本替换地区判定、放开 HUD 侧栏条件，设置合成动作栏、切换开关并截图。两处 Mixin 均调用成功，日志 HUD accessor 0 null、Tab access 1，客户端正常退出。测试驱动未进入交付物。
- [编辑器四条样例](2026-12-19_19.29.09.png) · [模拟 Garden 开](2026-12-19_19.29.12.png) · [同一背包关](2026-12-19_19.29.14.png) · [合成动作栏](2026-12-19_19.29.16.png) · [到期隐藏](2026-12-19_19.29.20.png)。魔力 350 加 50 默认合并显示 400。单人 Tab 没有 Speed，运行时速度条隐藏。

尚未验证真实 Hypixel 的侧栏、Tab、Configure Plots、自定义名称、切服重连、配方书和携物切换、各种缩放及模组组合。未做纯原版与开关两组同输入的槽位、出站包类型、数量和顺序对照。未在实服加载成品。公开发布暂缓。

## U0-020 中转入口修复 · 2026-12-19

上述初版摘要对应 0225603。修复包 SHA-256 为 `62413d0170db12984e9fa9474c9f3be10d2420bd65280bcc53ab1aff66c51c43`。本机 26.3-Fabric 连接日志确认使用中转，已下载服务器包包含属性图标。未读取实服游戏画面。修复保留侧栏模式校验，增加品牌或资源标识回退，不发起请求。资源存在只用于界面识别，不能认证服务器。

clean build、两种 NA 类路径和直连、品牌中转、资源包中转、模式切换、相似域名、错误标题六项测试通过。临时单人客户端用中转地址 ServerData 和同路径占位图，设置客户端侧栏和动作栏，保留完整识别分支。[SKYBLOCK](2026-12-19_19.40.51.png) 显示生命、魔力、防御，[切换为 BED WARS](2026-12-19_19.40.52.png) 后三条消失，原消息仍在。成品不含测试地址、模拟资源或驱动。Speed 和 Garden 实服内容仍待重启验证。

## 2026-12-19 · U0-020、U0-021、U0-022

基线 89ae637。主审复核源码 Agent 和独立安全 Agent 的结论。沿用上列规则和 26.3 环境。真实客户端单人存档副本中注入合成输入，未连接 Hypixel。

- LocationFeed 仅注册一次 HypixelModAPICallback.EVENT，读取现有位置事件的 serverType、mode，断线清空。不调用 subscribeToEventPacket 或命令。临时工程使用本机验证的 1.0.2 桥接包，向本地事件回调传入合成 LocationPacket，确认 GARDEN → OTHER。未收到位置事件时回退原侧栏、Tab 判定。
- Health、Mana 在原版对应 HUD 层各包装一次绘制，分别控制红心与饱食度。保留经验、护甲、坐骑和氧气。未取消 extractPlayerHealth，隐藏时跳过该层的绘制计算，抖动效果可能与原版不同。默认锚点回到快捷栏上方 35，已拖动的位置不变。
- 26.3 Hud.extractOverlayMessage 的 overlayMessageString 共三次读取，判空、测宽和绘制共享同一个过滤副本，纯属性消息第一次判空即退出。不写回原文、不取消收信。按 Health、Defense、Mana 各自开关及解析结果隐藏重复项。模型测试覆盖私用字符、格式码、分项开关、无效输入、回血、技能颜色。[纯属性](2026-12-19_19.52.33.png) · [混合技能提示](2026-12-19_19.52.34.png) · [离开模式](2026-12-19_19.52.35.png)。
- 无 API 时用临时中转地址、资源占位与 SKYBLOCK 侧栏，对同一条合成消息执行[全开](2026-12-19_19.54.29.png)、[关 Health](2026-12-19_19.54.30.png)、[全关](2026-12-19_19.54.31.png)对照。分别恢复红心、生命文本及其余原版显示。
- 右侧设置轨道在内容超出时显示。测试驱动首次传入按钮 0，26.3 左键常量为 1。改用 InputConstants.MOUSE_BUTTON_LEFT，验证[顶部](2026-12-19_19.52.36.png)、[拖到底部 8/8](2026-12-19_19.52.38.png)、[滚轮回退](2026-12-19_19.52.39.png)。仅 U 菜单处理鼠标。
- clean build、模型回归、带与不带 NA 的 JAR 检查通过。SHA-256 为 `926e4fa20a4fb652a42d77393e7c6b147e7c47ce885c9ea53d70e0ee443ee578`。真实服位置事件、与其他 HUD 模组同时改写动作栏、网络包序列及物理鼠标操作待测。

## 2026-12-20 · Garden 二次移植 U0-017 / U0-023

基线 74abca9。用户明确要求照搬 Skyblocker 点击、关屏、冷却和排队逻辑。此项为本地测试例外，取代本页早先仅展示的范围。主审复核源码分析和独立安全 Agent 意见，未取得 Hypixel 对指令快捷操作、排队及虫害映射的认可。暂不公开发布。

- [地块面板](garden.png)和[自定义图标](garden-icons.png)。保留上游背景、格距、菜单槽位顺序、原版按钮与图标缩放。按用户要求左置，空间不足缩小，配方书展开或携物时隐藏，保留原版状态效果。通过 Fabric 屏幕事件按当前坐标处理点击，没有新增 Mixin。面板命中会消费鼠标事件，不模拟槽位点击。
- 关闭 Configure Plots 读取前五行中间五列。按档案保存地块名、物品图标和自选项。档案来自可选 ProfileAPI 或玩家已有的 Profile ID 消息，未知时仅会话有效。测试不用真实档案。Tab 的 Plots 行转地块红框，按三秒间隔采样。谷仓固定磁石。特殊作物用原版物品近似，未内嵌 NEU。
- 26.3 单人存档副本，以合成地区、UUID、菜单和虫害数据运行，经过真实 ScreenEvents.remove、InventoryScreen 和 Fabric 鼠标回调。测试副本把命令发送端替换为日志。快速点击依次记录 plottp Farm-1、plottp barn、desk、warp garden、setspawn 各一次。图标编辑无命令。独立关屏测试另有一次 plottp Farm-1，PLOT CLOSED true。仅验证分派与顺序，未在服务器发送。
- 首次保存缺目录已修复。验证首次创建、重启重载、换档隔离、恢复 custom=11、标题拖动 25/20、Shift 右键复位 0/0。模型覆盖 25 格边界、虫害解析、200 ms 冷却、先进先出和清空。每个手动动作至多一条指令，切档、离开或关闭模块清空未发项。关屏选项会走原版 onClose。
- clean build、带和不带 NA 的成品检查均通过。测试 JAR SHA-256 为 `0a86831101a9fc9b16b8adbd0663cf6ddc74fa0ebadd3088a82d19262f9d2b67`。未验证真实 ProfileAPI 数据、真实 Tab 格式、服务端执行与出站包对照、第三方背包组件冲突。
