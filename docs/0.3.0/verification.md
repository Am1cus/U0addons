# Puzzle Skipped Detector 验收记录

2026-12-13 · main / c53e730 工作区 · [判定规则](rules.md) · [问题追踪](../../ISSUES.md)

## 正式版 0.3.0 单项审查 · 2026-12-13

本节为 [v0.3.0](https://github.com/Am1cus/U0addons/releases/tag/v0.3.0) 的最终状态。下方两轮记录保留开发历史。基线 c53e730，Minecraft 26.3、Loader 0.20.1、API 0.165.0+26.3、IDEA JBR 25.0.2。

- U0-016 已解决。移除开发入口和源码排除，唯一入口 U0addonsClient 从 Fabric 获取 noammaddons 版本，匹配 1.3.7 才注册适配器。默认关闭，无开发环境判断。NA 和 Kotlin 由玩家另装。运行时按版本匹配，不校验用户文件摘要。
- 读取时机、信息和副作用沿用第二轮记录。清房提示改为“离开时分支已清”，不推断由该玩家清房。采用客户端消息分支，未新增发包调用、Mixin 或操作模拟。没有进行真实通信对照。
- 主 Agent 复核独立安全、测试意见和两份官方规则。按本次明确的正式发布指示，U0-010 仅对本功能作发布例外。自动点名的允许类别仍未明确，保留误判和规则风险提示。见[发布说明](release.md)和[第三方档案](../../THIRD_PARTY.md)。
- 分别用 26.3 的 legit、cheat 官方附件 clean build，公开接口签名一致，产物逐字节一致。校验 0.3.0 清单、唯一入口、检测器、采样器与适配器，无 NA、嵌套 JAR、测试类或 Mixin。SHA-256 为 `4c75f2e5ce86871b77bd19c4d6b1bbf49758d47197ff36668d159fcfad4a661f`。
- 40 项过门案例、离散采样与配置回归通过。使用实际成品 JAR 运行 [JarCheck](../../src/modelCheck/java/dev/u0addons/JarCheck.java)，分别将 NA 加入或移出类路径，传入缺失、错版和匹配版本，核对模块注册、启停、收藏、原 HUD 和旧配置。未调用游戏初始化、真实 NA 运行逻辑或地牢 tick。未验证游戏内显示、服务端延迟及实际误报率。

## 运行示例

在项目根目录用 IntelliJ IDEA 自带的 JBR 25 执行以下命令。不启动游戏。

```sh
export JAVA_HOME="$HOME/Applications/IntelliJ IDEA.app/Contents/jbr/Contents/Home"
./gradlew checkClientModel
"$JAVA_HOME/bin/java" -cp build/classes/java/modelCheck:build/classes/java/client dev.u0addons.puzzle.PuzzleReplay docs/0.3.0/example.txt
```

[示例](example.txt)的实际输出如下。丙在水房内失联，未产生提示。

```text
docs/0.3.0/example.txt
400 ms  甲  Skip  路线清完
5700 ms  乙  Skip  水房停留
```

## 编写离线案例

[回放器](../../src/modelCheck/java/dev/u0addons/puzzle/PuzzleReplay.java)逐行读取指定文件。每个文件独立，可在命令末尾列出多个文件。使用虚构玩家代号，输入按发生顺序排列。空行和以 # 开头的行忽略。

| 指令 | 含义 |
| --- | --- |
| path D F A B W | 相邻代号之间有双向门。先列出全部路径，多格房使用同一代号 |
| start W D | 指定水房和入口，开始一局。再次使用时沿用图，清空房间状态、玩家记录和去重结果 |
| state A WHITE | 更新房间。WHITE、GREEN 算清完，OPEN 表示明确未完成。UNKNOWN、FAILED 和缺失状态都不触发水房判定 |
| at 100 甲 B | 毫秒、玩家代号、房间。首次记录只定位，之后按明确的过门时刻输入。相同房间的重复记录不重置进入时间 |
| gap 甲 | 失联、死亡、传送、身份或位置来源不可靠时中断本段记录。下一条重新定位 |

[检测器](../../src/client/java/dev/u0addons/puzzle/PuzzleSkippedDetector.java)沿唯一水房出口向外找到首个岔路或入口。到过紧邻水房的房间，再退回边界时检查沿线白勾或绿勾，其他分支不参与。水房直接连岔路时没有普通房间，暂不触发路线条件。正常离开水房且本次停留至少 5000 ms 可独立触发。每局每名玩家对指定水房最多提示一次。

模型假定输入的门关系完整，不能从缺失的边推断真实岔路。时间戳代表已知事件，无自动停更检测。未标记 gap 时，模型按连续停留计算。每局只处理一个指定水房。

## 第一轮单项审查记录（离线原型，保留历史）

- 版本与范围。Minecraft 26.3、Loader 0.20.1、Fabric API 0.165.0+26.3、IDEA JBR 25.0.2。Java 检测器、回放器及[测试](../../src/modelCheck/java/dev/u0addons/puzzle/PuzzleChecks.java)仅在 modelCheck。
- 来源和时机。只读取手写合成场景，在离开事件输出到本地终端。无原版可见的自动归因消息证据。依据 2026-12-13 [官方规则及上游复核](research.md#原版可见时机与规则)，实时点名无明确允许类别。未移植 NA 代码、数据或依赖。
- 影响。无新增客户端事件、配置、游戏状态写入、Mixin 或联网。独立安全审查及主 Agent 均核实 main、client 与 build.gradle 相对基线无差异。
- 静态与离线验证。独立测试复核发现 U0-012，修复后原复现输入无输出。最终执行 ./gradlew clean build 通过，32 个单项案例加 4 种水房状态各 2 项，共 40 项，原有模型回归通过。核对 0.2.0 JAR 无检测器、测试类、嵌套依赖或示例，SHA-256 为 `a568de286670f96a581766d5e4b9c830f45793774fb5d6687993d474be885d94`，与原发布包一致。
- 运行范围。用户补充无需启动游戏前已完成隔离单人无模组基线，随后按要求终止安装组，未执行关闭组。未进行三组比较，不作为水房验证。未接入 Hypixel、实际地图、身份绑定或聊天。U0-009、U0-010、U0-011 未关闭。
- 结论。2026-12-13 主 Agent 验收离线模型通过。游戏内检测未接入，未发布 0.3.0。

## 第二轮单项审查记录 · 0.3.0-dev

2026-12-13，main / c53e730 工作区。沿用 26.3、Loader 0.20.1、Fabric API 0.165.0+26.3 和 IDEA JBR 25.0.2。主 Agent 复核独立源码、测试和安全意见。按最新 [REMINDS](../../REMINDS.md) 以 NA 的接口为信息边界。

### 两个构建目标

- 普通构建执行 `./gradlew clean build`。已通过。JAR 为 u0addons-0.3.0-dev.jar，SHA-256 为 `20f3cb22195ac0648de9f398cf5b4edcf568d3775e424ad37e0154114b5ef937`。检查清单只有 U0addonsClient，未包含 puzzle、NA、测试、Mixin 或嵌套 JAR。菜单保留原占位。
- 开发编译执行 `./gradlew preparePuzzleDev -PnaJar=/本地路径/NoammAddons-1.3.7-26.3-cheat.jar`。核对[依赖摘要](../../THIRD_PARTY.md)，正确附件通过，错用普通 JAR 时拒绝编译。输出 build/puzzleDev 展开目录，只含一个 PuzzleDevClient 入口。没有生成带检测器的模组包。该目录不含 NA 或其运行依赖，未启动游戏。
- 核对普通包和开发目录的入口、类及依赖。开发入口限 Fabric 开发环境和 noammaddons 1.3.7。未匹配时保留占位。普通 runClient 不加载开发入口。开发菜单沿用 puzzle ID 和收藏，puzzle.enabled 默认关闭，puzzle.reason 默认开启。无新增 HUD 组件。

### 采样与显示

[NA 适配器](../../src/client/java/dev/u0addons/puzzle/NaPuzzleFeature.java)由原有 END_CLIENT_TICK 分发，只在启用时读 NA。地牢开始且未结束、未进 Boss 时，读取房间名、门两端、主格状态、扫描完成标志和队友列表。按 NA 当前存活队友实体位置查房，跳过本人、死亡、实体缺失或身份不符的记录。没有使用远端头像插值，实体不可见时可能漏报。

[采样会话](../../src/client/java/dev/u0addons/puzzle/PuzzleSession.java)仅在扫描完成、有入口且门两端可解析时允许路线判定。停留以最后一次房内采样减首次房内采样，离开时才触发。采样相隔超过 250 ms、时间倒退、实体变更、水平位移超过 8 格或丢失队友时中断对应记录。250 ms 和 8 格是开发暂定值，尚未用地牢数据校准。客户端持续收到 tick 不能证明服务端持续更新位置。会话按玩家去重，停用、换世界或换局清空。

示例消息为“[U0] 甲 疑似跳过水房（清完分支后离开）”。核对 26.3 字节码，使用 ChatListener.handleSystemMessage(component, false) 的客户端分支。无新增 Mixin、输入、游戏数据写入或发包调用。普通配置只存显示偏好和开关，不保存队友轨迹。

### 结果和限制

原有 40 个过门案例、[离散采样检查](../../src/modelCheck/java/dev/u0addons/puzzle/PuzzleSampleChecks.java)及模块启停回归通过。覆盖 4999/5000 ms、间隔、身份切换、位移、完成状态、旁支变化、去重及不完整地图。U0-013 至 U0-015 已按静态和合成证据处理。

本轮按要求未启动 Minecraft。实际 NA 加载、地牢轨迹、聊天显示和出站对照未验证。基于 [Hypixel 模组规则](https://support.hypixel.net/hc/en-us/articles/6472550754962-Hypixel-Allowed-Modifications) 和 [SkyBlock 规则](https://support.hypixel.net/hc/en-us/articles/4508088842898-Hypixel-SkyBlock-Rules) 的当日复核，自有逻辑增加的跳题归因没有明确允许类别。U0-010 保留，开发入口不进入普通 JAR。未发布。
