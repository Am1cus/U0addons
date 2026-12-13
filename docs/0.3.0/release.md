## Puzzle Skipped Detector

Minecraft 26.3 · Java 25 · Fabric Loader 0.20.1 · Fabric API 0.165.0+26.3

下载 `u0addons-0.3.0.jar`，放入 mods 文件夹并移除旧版。水房提醒还需单独安装 [NoammAddons 1.3.7](https://github.com/Noamm9/NoammAddons/releases/tag/1.3.7) 的 26.3 构建和 Fabric Language Kotlin 1.14.2+kotlin.2.4.21 或兼容新版。未安装 NA 或版本不匹配时，其他功能仍可使用。

进入世界后按 **U → 地牢 → Puzzle Skipped → 启用**。默认关闭，可单独关闭触发原因。以下任一条件满足时，在本地聊天提示疑似跳过水房的队友 ID。

- 队友到过水房相邻房间，退回岔路口或入口时该分支均为白勾或绿勾，水房仍未完成。其他分支未清不影响判定。
- 队友单次在水房内连续采样至少 5 秒，离开时水房仍未完成。

同一局连续启用期间，每名队友最多提示一次。只处理能关联到当前世界存活实体的队友。距离过远、传送、地图未扫全和延迟可能导致漏报或误报，提示不能证明玩家责任。

已通过两种 NA 1.3.7 构建的编译检查、成品 JAR 有无 NA 的模块注册检查及合成测试。未在实际地牢验证。Hypixel 未明确允许此类自动归因，使用前请阅读 [Hypixel 模组规则](https://support.hypixel.net/hc/en-us/articles/6472550754962-Hypixel-Allowed-Modifications) 和 [SkyBlock 规则](https://support.hypixel.net/hc/en-us/articles/4508088842898-Hypixel-SkyBlock-Rules)。

SHA-256 为 `4c75f2e5ce86871b77bd19c4d6b1bbf49758d47197ff36668d159fcfad4a661f`。
