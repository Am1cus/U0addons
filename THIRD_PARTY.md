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

以上组件均不嵌入模组 JAR。项目自身许可证待定，分发前复核许可兼容性。

## 移植源码与素材

目前无移植项。每次引入或更新时按以下格式登记，保留历史来源。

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
