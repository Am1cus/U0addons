# 0.2.0 本地验收 · 2026-12-13

基线 main / 04aa0ab，发布标签 v0.2.0。macOS Apple M2、IntelliJ JBR 25.0.2、Minecraft 26.3、Fabric Loader 0.20.1、Fabric API 0.165.0+26.3。发布前再次完成独立安全与测试复核，未发现阻断项。

## 构建和审查

- `./gradlew clean build` 通过，包含 `checkClientModel`。旧文件、单项异常、未知键、倒序注册列表切换、收藏、双组件逆序命中、独立重置、写入失败回滚和损坏文件保护通过。测试刻意触发两次配置警告。
- `build/libs/u0addons-0.2.0.jar` SHA-256 为 `a568de286670f96a581766d5e4b9c830f45793774fb5d6687993d474be885d94`。已比对游戏加载副本。包内为客户端类、语言资源、清单和 fabric.mod.json，无测试探针、嵌套库、Mixin、自选图片或第三方移植资源。项目许可证仍待确定。
- 主 Agent 复核了安全和测试子 Agent 意见。修复了配置失败提交、搜索状态、窄屏返回、编辑器尺寸等问题。最终包经独立静态复核。见[问题档案](../../ISSUES.md)。

## 单项审查记录

2026-12-13 核对 [Hypixel Allowed Modifications](https://support.hypixel.net/hc/en-us/articles/6472550754962-Hypixel-Allowed-Modifications) 和 [SkyBlock Rules](https://support.hypixel.net/hc/en-us/articles/4508088842898-Hypixel-SkyBlock-Rules)。本地外观与自身装备 HUD 按 Cosmetic HUD 范围评估。未移植第三方功能，SDL 来源见 [THIRD_PARTY](../../THIRD_PARTY.md)。

| 项目 | 数据与时机 | 事件和副作用 | 结果 |
| --- | --- | --- | --- |
| 菜单、模块、设置 | 本地声明及配置，快捷键打开菜单时 | 沿用客户端 tick、原版按键与 Screen，写本地配置，五个占位无运行逻辑 | 搜索、收藏、显示模式、颜色、缩放和启停通过 |
| 菜单背景 | 玩家选择的本地图片，仅菜单中显示 | SDL 选图或文件拖入，应用后写本地副本，切屏释放纹理 | PNG、JPG 加载、适配、取消和恢复通过，原生文件对话框待人工验证 |
| Current Mask | 本人背包头槽图标、悬浮名，所有世界佩戴时 | ARMOR_BAR 后只读绘制，隐藏 HUD、空槽、关闭时跳过 | 本地钻石头盔、空槽、关闭、F1 通过 |
| HUD 布局 | 启用且佩戴时显示真实装备，其余用样例 | 编辑器独占绘制，原版鼠标事件只修改布局 | 拖动、释放、滚轮、右键和返回通过，双组件仅做模型测试 |

## 运行方法与结果

在仓库外复制开发工程的构建配置与本地单人存档，以独立 Fabric 测试入口运行 `./gradlew runClient`。把构建好的 JAR 放入隔离目录的 mods，基线组移除它。测试入口向原版 KeyboardHandler、MouseHandler 提供输入，使用游戏截图并在本地连接编码前记录出站类名。文件测试调用界面 onFilesDrop。测试入口、观察器均未打入产品。未连接 Hypixel。原工程的 run 配置和存档未用于写入。

- [菜单](evidence/menu-final.png)和[搜索](evidence/search-final.png)在 550×360 逻辑尺寸测试。切换仅图标、粉色强调条和缩放后正确预览，收藏保存为 mask。前一轮 1100×720 验证旧文件 110% 与非默认坐标、刷新配置后背景恢复和开关。
- [开启](evidence/world.png)、[关闭](evidence/disabled.png)与 [F1](evidence/hidden.png) 对照。三组原版右键佩戴均从手持钻石头盔、空头槽变成手空、头槽佩戴，后续检查点保持一致。
- [拖动并滚轮到 110%](evidence/drag-final.png)后 Esc 保存，重新进入[右键重置](evidence/reset-final.png)，配置恢复 0.03、0.08、100，未知键 test.unknown 仍为 retained。
- [JPG 应用](evidence/bg-final.png)、[PNG 完整显示](evidence/contain.png)、[取消](evidence/cancel.png)、[应用](evidence/applied.png)。使用原型和前轮截图作输入。缺失图片回退成功。
- [360×240 窄屏](evidence/compact.png)使用 K 重绑，U 不开菜单、K 可打开。搜索 ms 后向左插入 a，得到 mas，光标位于 2。Esc 从详情[返回列表](evidence/compact-return.png)保留过滤词。[日志](evidence/small2.txt)

## 出站对照

首轮加载中的区块回执数量不同。最终三组使用同一份存档副本、视距 3，进入世界后预热 120 tick，再从观察器收到的第一条消息截取至第 150 个 ClientTickEnd（含）。日志中 PROBE 20 为完整采样缓冲，尾部可能多出一至两个 tick。

| 组别 | TickEnd | UseItem | Pos | Rot | 合计 |
| --- | ---: | ---: | ---: | ---: | ---: |
| [未加载 U0addons 初测](evidence/final-base.txt) | 150 | 1 | 7 | 1 | 159 |
| [未加载 U0addons 复测](evidence/repeat.txt) | 150 | 1 | 7 | 0 | 158 |
| [启用](evidence/final-on.txt) | 150 | 1 | 7 | 0 | 158 |
| [关闭](evidence/final-off.txt) | 150 | 1 | 7 | 0 | 158 |

脚本逐项比对三组 158 条消息，类名与顺序一致。基线初测第 116 条额外出现 Rot，未查明触发原因，复测未重现。对照保留相同的装备、F1、U 输入，只有安装组执行菜单内部操作。基线仍加载 Fabric、API 与测试入口。未比较消息载荷。

## 待验证

原生文件选择器和跨平台行为、极长物品名、真实多组件同时绘制、同进程断线重连、离开 SkyBlock、网络延迟与正式多人环境尚未覆盖。初测 Rot 差异保留跟踪。2026-12-13 重新核对两份官方规则及第三方分发范围。未引入移植代码或嵌套依赖，Gradle Wrapper 自带许可，项目未指定开源许可。
