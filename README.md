# U0addons

Minecraft 26.3 的 Fabric 客户端视觉模组，面向 Hypixel SkyBlock。安装时需同时安装 Fabric API 0.165.0+26.3。

## HUD 菜单

进入世界后按 U 打开菜单。可在「选项 → 控制 → 按键绑定 → U0addons」修改快捷键。单人游戏不暂停。按 / 搜索名称和说明，点星标收藏，窄屏用「列表」返回。Esc 逐层退出。五个地牢条目只有说明。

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

构建产物位于 `build/libs/u0addons-0.2.0.jar`。启动开发客户端后在 `run/logs/latest.log` 中搜索 `U0addons client initialized`。首次运行需下载游戏资源。

构建包含 `checkClientModel`，检查配置兼容、异常写入、收藏、占位项和双组件布局。测试类不打包。测试会故意构造写入失败及非法转义，相关两条警告为预期结果。

## 开发与审查

- [路线图](ROADMAP.md) · [问题记录](ISSUES.md) · [0.2.0 验收](docs/0.2.0/verification.md)

- [开发约定](AGENTS.md)
- [功能边界和提交前自检](REMINDS.md)
- [第三方来源档案](THIRD_PARTY.md)
