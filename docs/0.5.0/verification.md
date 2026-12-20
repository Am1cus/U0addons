# 0.5.0-dev 导航本地验证

2026-12-20 · 基线 main 6526e8d · codex/quicknav · Minecraft 26.3 · Fabric Loader 0.20.1 · Fabric API 0.165.0+26.3 · JBR 25.0.2 · macOS Apple M2

**结论**　可供本地测试。单人模拟验证了客户端发送的命令和界面行为。单人服务器没有 Hypixel 命令，不能据此判定实服传送或开菜单成功。未发布。

[游戏背包](quicknav.png) · [编辑器](editor.png) · [固定按钮](settings.png) · [物品选择](picker.png) · [长列表](list.png) · [配方书](recipe.png) · [退出模式](disabled.png) · [标题高亮](skills.png) · [事件与包记录](events.txt)

## 上游与本地差异

[上游 QuickNav](https://github.com/SkyblockerMod/Skyblocker/tree/6549062cd4427d9ceef6fecc7010c6296c14f295/src/main/java/de/hysky/skyblocker/skyblock/quicknav) 的 14 组参数、标题全文正则、26×32 标签、25 像素步进、上下偏移、ContainerScreen 高度修正、100 ms 提示、选中淡入和 1000 ms 确认及临时选中保留。8–11 默认要求双击。固定按钮不主动关屏。上游 getAlpha 返回 0–1 且判断 <255，因此保持每帧后层绘制，选中再叠前层。配置页使用 U0addons Panel，按模块分开保存，两项开关默认关闭。配置使用原 ConfigStore 原子提交的两个 JSON 字段，额外按钮以 UUID 区分。

- NavLayers 对 Screen.extractBackground 内 Hud.extractDeferredSubtitles 前、extractRenderStateWithTooltipAndSubtitles 内 extractBackground 后各注入一次，不取消原版渲染。ContainerBounds 只读实际 leftPos、topPos、imageWidth、imageHeight。保留 Catharsis 隐藏谓词入口和原版创造栏回退。
- Fabric AFTER_INIT 建立每屏会话，同屏缩放复用。MouseHandler.onButton 进入 Fabric allowMouseClick，按实时坐标选择首个命中，配对消费该键 drag/release。原版 AbstractContainerScreen.mouseReleased 可以独立操作槽位，因此持物命中只消费，不执行。编辑器使用同一绘制代码及空回调。新增按钮仅在背包显示，冲突或越界隐藏，窄屏配方书覆盖时暂停导航。
- QuickNavButton / QuickNavConfirmationButton 收到空手左击后只接受单行 / 指令。沿用 MessageScheduler 的严格大于 200 ms 冷却和客户端 END_CLIENT_TICK 重试，合入 Garden FIFO。发送走原版 connection.sendCommand，排除聊天和通用定时任务。普通导航排队期间若换屏、携物、禁用或离开环境会取消。自定义关屏只调用一次 onClose，允许其正常关屏后发送。Garden 仍按原档案及区域清理。
- 继续使用位置事件和现有侧栏、品牌、地址、资源回退。无强制开发模式开关。物品库是固定快照，8,411 条 NEU 数据加 39 个菜单头颅，另有原版注册表。8,292 条使用新版 overlay，119 条按旧格式映射，旧版生物蛋用猪刷怪蛋表示。CORAL_NPC 缺材质，保留普通头颅。5,181 个材质值已校验 Base64、JSON 和材质地址。实际图片依赖游戏缓存及材质服务。详见[来源与许可](../../THIRD_PARTY.md)。

## 实验设计和结果

隔离工程用 runClient 启动单人存档副本，未加载 Skyblocker、NA 和 Hypixel API。临时驱动只提供输入、测试数据和观察点。将服务器信息设为 relay.example、品牌 Hypixel BungeeCord，侧栏 SKYBLOCK 和 ⏣ The Garden，保留正式的 SkyBlock.active、Garden 判断、注册和发送路径。用 Connection.send 三参数重载记录 Serverbound 命令和容器包。对照组只有 Fabric、输入及观察代码。events.txt 是筛选后的记录，QPACKET 数字为客户端毫秒，QNATIVE 数字为驱动 tick 和 GUI 坐标。没有抓取其他类型的网络包。

| 项目 | 观察 |
| --- | --- |
| 1–2 固定标签 | 通过 MouseHandler.onMove/onButton 快速依次点击 14 项，需确认项点两次。20558 至 23503 ms 收到 skills 到 craft 各一条，间隔 203–250 ms。模拟 Your Skills 三行容器，首项高亮且可点 |
| 3–4 图标和文字 | 小麦发送 warp garden，文字按钮发送 warp dungeon_hub。两库切换成功。搜索 Hyperion、选择、应用并保存后保留 custom_data.id。8,450 项经 ItemParser 解析无空栈，未逐张比对远程材质 |
| 5–8 编辑与持久化 | U 键映射进入导航，打开配置、布局及编辑表单。合成鼠标操作完成拖动、滚轮、复制、删除、保存，从两项读回 X=33、Y=90、宽 24，重启读回 X=33。添加 9 项后长列表偏移依次为 3、滚轮 2、点轨道 0、拖动 3，取消草稿。320×240 表单控件下缘未越界 |
| 9–10 确认和队列 | 连点 Skills 两次、Collection 一次、Home 两次，仅收到 skills、collection、is。快速点击后关闭背包，待发 Collection 被清除。可选关屏一次 Close 和一条命令 |
| 11–13 布局 | 打开配方书后标签随背包平移，Garden 隐藏。关闭后重开背包恢复布局。GUI Scale 4→3，620×380→827×507，调整窗口后重测 14 项。Garden 同屏单独占位 |
| 14–15 持物与槽位 | 持一颗钻石左右交替按下，同屏 resize 后分别松开，仍持一颗，无命令或丢弃包。第 36 槽取放各一条 PICKUP，最终空手，与独立基线相同。早期两次点击仅隔 244 ms 时原版进入 PICKUP_ALL，最终对照统一间隔 9 tick |
| 16–17 切换和关闭 | 改 LOBBY、关模块及断线重新进入普通单人世界后，在原标签位置空手点击均恢复原版 -999 THROW 空栈包，与基线一致。主世界往返下界，合成侧栏仍在，重连不再匹配 |
| 18–20 独立运行和编辑隔离 | 无 Skyblocker、NA 启动和实际入口通过。预览、编辑、搜索、增删和保存期间未记录命令。临时测试类未打包 |

## 审查与交付

2026-12-20 主审与独立审查 C 核对 [Hypixel 模组条款](https://support.hypixel.net/hc/en-us/articles/6472550754962-Hypixel-Allowed-Modifications)及 [SkyBlock 规则](https://support.hypixel.net/hc/en-us/articles/4508088842898-Hypixel-SkyBlock-Rules)。原版来源为当前打开的容器标题、位置、玩家背包与配置图标。手动发送一条指令、必要的事件消费和关屏按用户明确授权列为 U0addons 纯视觉约定的单项例外。官方禁止自动化，未明确认可本功能。未做真实 Hypixel 中转、位置事件切服、实服响应、跨模组输入竞争、Catharsis 隐藏、全屏切换及所有资源包对照。详见 U0-025 至 U0-027。

Java 25 执行 ./gradlew clean build 成功，旧配置及 300 个 UUID、五个锚点、顺序与冷却、带和不带 NA 的成品注册通过。核对 u0addons、0.5.0-dev、客户端入口 dev.u0addons.U0addonsClient、五个 Mixin、语言、原有纹理、索引、LGPL/GPL/NOTICE、NEU MIT。无嵌套 JAR 或测试类。源码 ZIP 与 src 逐文件一致。

- u0addons-0.5.0-dev.jar SHA-256 `57e40b5558ddfd388e610c7a8501dc36c45292939fe65d81722614823b317d60`
- u0addons-0.5.0-dev-sources.zip SHA-256 `3c2f4e60a3cf2c08e70b2fa245664beb1267429c2884436481dbecdb0c2435d6`

## 0.5.0 正式版 · 2026-12-20

上文截图和模拟数据来自开发版。随后按实机反馈调整分类换行、删除锚点与关屏控件，底层兼容旧配置。用户确认 HMCL 更新后正常。正式包与该开发包逐项比对，文件列表一致，差异限于版本元数据、NOTICE 和三个 UI 类。javap -p -c 比对仅见菜单版本字符串变化。重新执行 clean build，模型测试及带和不带 NA 的注册检查通过，核对 JAR 许可与源码 ZIP。未重复进行实服发包测试。

- u0addons-0.5.0.jar SHA-256 `f247fd689015cf64184b2ef7b0fdda3f175d9db5ec5de7282f659eb840db0559`
- u0addons-0.5.0-sources.zip SHA-256 `c2ff002ec05935e27b833b8cb13ded4b9fa8eeac989b9cd686e524e056becf4b`
