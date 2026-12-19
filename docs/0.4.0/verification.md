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
