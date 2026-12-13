# 0.3.0 · 水房跳过判定研究

> 本文保留前期研究结论。当前交付范围见[正式版验收](verification.md)和[发布说明](release.md)。

2026-12-13 · U0addons main / `c53e730` · [路线图](../../ROADMAP.md) · [问题记录](../../ISSUES.md)

**最新需求见[双条件判定与离线样例](rules.md)。** 路线清完后离开、单次进水房至少 5 秒后离开，两者独立触发。先前的唯一出口假设作废。下文保留当时分析供追溯。规则与归因风险仍见 U0-010。

## 初版假设（已被双条件判定取代）

暂按下图理解“周围没有其他房间”。A 是玩家所在的整间房，P 是来路，W 是水房。只数门连接的独立房间，排除来路后仅剩 W。另一种理解是 W 自身只有一个入口。两者的差别见右图。

```text
唯一前路                  水房单入口，但 A 另有出口

P ── A ── W               P ── A ── W
                               │
                               B
```

右图中走向 B 是否算跳过，取决于需求定义。左图也可能有尚未显示的 B。没有看见出口不能证明没有出口。即使完整知道左图，以下两次经过也可能产生相同的观察结果。

| 两次地图刷新之间发生的事 | 刷新时看到的结果 |
| --- | --- |
| 甲在 A 折返 P，没有进 W | 甲从 A 移至 P，W 未完成 |
| 甲短暂进入已发现的 W，队友接手后甲回 P | 甲从 A 移至 P，W 未完成 |

这是逻辑反例，未测量服务器刷新间隔。死亡、传送、多人重叠、图标丢失以及分工都会进一步削弱归因。增加等待时间不能恢复缺失的观察，也不能证明玩家意图。

## 上游身份与版本

- [Noamm9/NoammAddons](https://github.com/Noamm9/NoammAddons) 的[模组清单](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/resources/fabric.mod.json5#L6-L42)列出作者 Noamm、源码地址和两种构建。与 [README](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/README.md) 和 [CI](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/.github/workflows/build.yml#L62-L90) 相互印证。
- 截至核对日，[最新公开 Release 1.3.7](https://github.com/Noamm9/NoammAddons/releases/tag/1.3.7) 发布于 2026-12-10。[附件清单](https://github.com/Noamm9/NoammAddons/releases/expanded_assets/1.3.7)包含 `NoammAddons-1.3.7-26.3-cheat.jar`。标签解析到 [8c11e4f0d6e33fe12cec7bbc55f852c343d69df8](https://github.com/Noamm9/NoammAddons/commit/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8)。下面代码链接固定在此提交。只核对发布元数据和源代码，未运行上游脚本或二进制。
- 默认分支 multiversion 当时为 [b41f71388718a2a21769a55cee1dc5c605d2926b](https://github.com/Noamm9/NoammAddons/commit/b41f71388718a2a21769a55cee1dc5c605d2926b)。与标签比较，七个变更文件未涉及下述地图核心。26.3-legacy 为旧分支。Cheat 是同一源码的构建变体，设置名为 [Cheater Map](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/features/impl/dungeon/map/MapConfig.kt#L17-L22)，默认关闭。
- 查找跳题、水房相关名称并追踪状态消费者，未找到这个版本直接实现所述点名判定。[ClearInfoUpdater](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/map/handlers/ClearInfoUpdater.kt#L23-L40)统计完成时在房内的人，[RoomAlerts](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/features/impl/dungeon/RoomAlerts.kt#L44-L54)排除了除 Blaze 外的谜题。两者都不能反推谁跳过了水房。

## 数据怎样汇合

| 环节 | 固定源码与作用 | 对需求的影响 |
| --- | --- | --- |
| 地图更新 | [MapUpdater](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/map/handlers/MapUpdater.kt#L30-L78) 在主线程地图包处理后优先取快捷栏索引 8 的地图 ID，回退到包 ID，读取世界地图并校准。[HotbarMapScanner](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/map/handlers/HotbarMapScanner.kt#L32-L135) 解析中心和侧边颜色 | 11×11 网格混排房间、门、连接格。空白可返回 Unknown，谜题格先生成[未知名称](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/map/core/RoomData.kt#L28-L31)，颜色不足以识别 Water Board |
| 区块识别 | [DungeonScanner](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/map/handlers/DungeonScanner.kt#L48-L112) 在地牢非 Boss 阶段按约 250 ms 间隔尝试扫描，换世界清空。[ScanUtils](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/map/utils/ScanUtils.kt#L26-L58) 加载核心值索引，用[方块列特征](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/map/utils/ScanUtils.kt#L89-L118)匹配名字 | 已加载区块可包含墙后和未探索区域。自身进出事件只比较本人当前房间和上次房间 |
| 远端补全 | [DataDownloader](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/init/DataDownloader.kt#L12-L86) 从独立服务取版本及数据包。[WebSocket](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/websocket/WebSocket.kt#L44-L52) 在有队友、格子非远端来源且会话活动时可发房间和门信息，[房间接收](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/websocket/packets/S2CPacketDungeonRoom.kt#L9-L22)及[门接收](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/websocket/packets/S2CPacketDungeonDoor.kt)可补未知格，本地区块可再覆盖 | 这是额外通信来源。未验证实际连接、当局收发或服务端内容。不能当作原版信息 |
| 房间与门 | [扫描分类](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/map/handlers/DungeonScanner.kt#L142-L190)区分房心、门和大房内部连接。[UniqueRoom](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/map/core/UniqueRoom.kt#L109-L147)合并多格，[DoorTile](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/map/core/DoorTile.kt#L30-L46)取门两端，[DungeonTree](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/map/handlers/DungeonTree.kt#L86-L99)对两个不同房间建双向边并缓存 | 贴边不代表通门，连接不代表门已开。缺失端点不会入图，当前度数只是已知连接数 |
| 探索与绘制 | [RoomState](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/map/core/RoomState.kt#L3-L13) 区分未发现、未开启、已发现、失败、清除和绿勾。[合并逻辑](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/map/handlers/MapUpdater.kt#L121-L175)按枚举顺序及谜题例外更新。[DungeonMap](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/features/impl/dungeon/map/DungeonMap.kt#L15-L22)注册 HUD，[MapRenderer](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/features/impl/dungeon/map/MapRenderer.kt#L97-L124)在 Cheater Map 下把 UNOPENED 改成 UNDISCOVERED 并绘制未发现格 | 修改的是 NA 内部共享状态。渲染过程也能改变后续判断，不能把渲染结果当成服务器探索记录 |
| 名字与谜题 | [DungeonListener](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/DungeonListener.kt#L240-L304)解析列表里的姓名、职业、死亡、谜题名和符号，[Puzzle](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/enums/Puzzle.kt#L7-L23)按名称关联房间 | 列表出现 Water Board 最多支持该名字及当时显示的状态，不能直接定位到某个门或某个人 |
| 队友位置 | [IMapState](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/java/com/github/noamm9/mixin/IMapState.java#L10-L14) 访问装饰表。MapUpdater 用 FRAME 标记本人，其他键末位数字索引存活队友。[DungeonPlayer](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/DungeonPlayer.kt#L19-L36)将图标换算为世界位置 | 映射依赖名单顺序，死亡、复活和缺失更新可能造成错配。[头像绘制](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/map/handlers/MapUpdater.kt#L79-L119)优先使用存活实体，否则用地图坐标或 350 ms 插值，不能补出真实路线 |
| 归属判定 | [RoomTile](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/map/core/RoomTile.kt#L17-L30)在主格状态变化时取本人实体位置、他人地图推算位置，按房名筛人。[更新顺序](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/map/handlers/MapUpdater.kt#L43-L48)先房间后图标 | 同一次更新中可能用旧位置归属新状态。没有状态变化时也没有对应的进出证明 |

## 原版可见时机与规则

用本地 26.3 游戏 JAR 静态检查了 ClientPacketListener.handleMapItemData、MapDecoration 和 MapRenderer.extractRenderState。接收地图更新与实际渲染分开，图标有类型、坐标、旋转和可选文本，无必填的玩家 UUID。未观察 Hypixel 实际发送的字段。

| 玩家此刻能看见什么 | 可保留的原意 | 不能补出的结论 |
| --- | --- | --- |
| 原版正在绘制的地图 | 当前像素、显示的标记和标签 | 未显示房间、具体水房坐标、无其他通路、无名标记的身份 |
| 打开 Tab 且对应行可见 | 该行实际给出的名字、符号 | 姓名与远处图标的配对、负责某个谜题的人 |
| 视野内实际可见的玩家、名牌和门 | 当下亲眼可见的相对位置 | 遮挡后的位置、完整历史、跳题意图 |
| 原版聊天实际展示的服务端消息 | 该条消息明示的事实与 ID | 由附近玩家、未完成状态或发言猜出的责任人 |

2026-12-13 复核 [Hypixel Allowed Modifications](https://support.hypixel.net/hc/en-us/articles/6472550754962-Hypixel-Allowed-Modifications) 的 General Guidelines、Cosmetic HUD 和 Disallowed Modifications，以及 [SkyBlock Rules](https://support.hypixel.net/hc/en-us/articles/4508088842898-Hypixel-SkyBlock-Rules) 的 Abusive Gameplay。前者明确排除小地图等显示，限制额外优势、自动操作和改变客户端交互或通信，归类不清默认不允许。后者另有限制违规修改、自动操作和漏洞利用的要求。两文均未直接裁定这个具体检测器。

按 [REMINDS](../../REMINDS.md) 拒绝区块透视、远端共享、地图重建、队友轨迹缓存和跨时刻自动归因。即使把输入限制在当时可见的截图，自动点名仍新增原版未给的结论。关闭开关、缩短缓存或改为本地消息均不解决这个问题。此结论是项目审查决定。

## 许可、依赖与 26.3

[LICENSE](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/LICENSE)、README 和模组清单一致声明 CC0-1.0。其覆盖范围内的作者自有代码可修改和分发，项目仍要求记录来源。不能据此推定外部数据、素材及依赖均适用 CC0。[data 分支快照](https://github.com/Noamm9/NoammAddons/blob/c38cfdc366007d47de7b5dded99b7b56964d6705/rooms-modern.json#L4311-L4318)把 Water Board 列为 1×1 谜题，未核实与下载服务逐字一致或独立授权。未复制代码、数据或素材，未新增依赖，[第三方档案](../../THIRD_PARTY.md)维持无移植项。

[26.3 配置](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/versions/26.3/gradle.properties)和[编译设置](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/build.gradle.kts#L92-L131)使用相同的 Minecraft、Fabric API 0.165.0+26.3 与 JVM 25。[上游版本](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/gradle.properties#L8-L20)使用 Loader 0.19.5，清单最低 0.19.5，本地 0.20.1 满足声明。NA 还用 Stonecutter、Kotlin 2.4.21、Fabric Language Kotlin、内部事件总线、Mixin 与访问扩展，构建包含 ClassGraph、item-data-fixer 和 Ktor。Iris、Mod Menu 为编译期引用，DevAuth 是运行配置。版本相符只说明目标一致，移植整个子系统会扩大依赖和通信范围。最小引入量为零。

## 下一步与验收条件

1. **优先核验原版。** 只看无地牢模组的正常游戏录像或截图。核实水房名称首次显示时机，以及是否有服务端原文明确同时给出 ID 和跳过事实。普通队聊、谜题失败、开门、死亡和完成消息均不算。当前没有这种消息的证据。
2. **可选方案 A，原位强调。** 仅当上一步成立，才研究在原版已展示的那一行改变文字颜色，沿用原始 ID 和措辞。无新聊天行、重发、过滤、点击事件变动、历史回填或持久化。先确认能在显示阶段保留签名、样式和聊天设置。仅凭 Fabric 接收事件不能确认最终可见，禁止用取消再发送替代。归类候选为 Cosmetic HUD，仍需单独审查。
3. **可选方案 B，只强调水房状态。** 若 Tab 已明确显示 Water Board 及状态，只在打开列表时原位强调该行，关闭即消失。无 ID、无地图、无跳题推断。此方案改变功能目标，需确认。缺乏可见样本或无法保持原版行为时继续占位。
4. **架构约束。** [ModuleRegistry](../../src/client/java/dev/u0addons/module/ModuleRegistry.java#L19-L41) 保留 puzzle ID、收藏和旧键。[入口](../../src/client/java/dev/u0addons/U0addonsClient.java)现有 tick 管菜单和世界清理，HUD 回调不能保证聊天或 Tab 正在显示。若确认可行，再用 [Feature](../../src/client/java/dev/u0addons/module/Feature.java) 的启停和 clearWorld，优先检查现有绘制事件。无合适事件先复核原版调用链和调用次数。本阶段不引入 Mixin、设置、监听器或后台任务。
5. **实现后单独验收。** 实际启动 26.3 客户端，在隔离环境同输入对照未加载、关闭、开启。覆盖无关模式、伪造队聊、格式变化、隐藏聊天、F1、切屏、断线重连、同世界离开地牢。回归收藏搜索、背景、旧配置、Current Mask 与 HUD 编辑器。对比点击、槽位、原文和出站消息类型、数量、顺序，跟踪 U0-009。独立安全与测试复核、clean build 和最终 JAR 复验后再申请发布确认。

## 单项审查记录

| 项目 | 结果 |
| --- | --- |
| 功能与基线 | Puzzle Skipped Detector，0.3.0 研究，main / c53e730 |
| 环境 | Minecraft 26.3，Loader 0.20.1，Fabric API 0.165.0+26.3，IDEA 自带 JBR 25.0.2 |
| 信息与允许类别 | 见可见时机表。自动归因无明确允许类别，两个原位着色方案待核实 |
| 事件、状态与通信 | 本轮仅改文档，无新增事件、Mixin、游戏状态写入、输入模拟或通信 |
| 来源与静态检查 | 以上固定链接。源码分析和独立安全意见由主 Agent 对照标签、原版类及规则复核，无引入项 |
| 基线验证 | 在仓库外导出 c53e730，以 IDEA JBR 执行 ./gradlew clean build，含 checkClientModel，通过。检查 JAR 仅见原有客户端类、清单和语言资源，SHA-256 为 `a568de286670f96a581766d5e4b9c830f45793774fb5d6687993d474be885d94`，与 [0.2.0 验收](../0.2.0/verification.md)一致 |
| 运行与未测项 | 未运行 NA、未连接 Hypixel、未做新功能游戏对照。原版信号与原位样式可行性未验证，见 U0-010、U0-011 |
| 结论 | 2026-12-13 主 Agent 复核。拒绝自动点名。替代方案待用户选择及证据复核，未进入 Java 阶段，未发布 |
