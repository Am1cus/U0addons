# U0addons

Minecraft 26.3 的 Fabric 客户端视觉模组，面向 Hypixel SkyBlock。安装时需同时安装 Fabric API 0.165.0+26.3。

## HUD 菜单

进入世界后按 U 打开菜单。在「选项 → 控制 → 按键绑定 → U0addons」修改快捷键。选择左侧条目查看说明，按 Esc 或点击「关闭」返回游戏。单人游戏不会暂停。

Current Mask 默认开启，在所有世界显示自己头盔槽的物品图标和原版名称。空槽或隐藏 HUD 时不显示。选择第 5 项可开关，其余五项仍为静态预览。

在菜单顶部选择「HUD 布局」。左键拖动组件，将鼠标移到组件上滚动缩放（50%–200%），右键恢复该组件的默认布局，按 Esc 保存并返回。关闭的组件和空槽在编辑时仍有预览。每个组件按剩余可用空间的比例保存位置，配置位于 `config/u0addons-hud.properties`。

## 本地开发

使用 Java 25、Fabric Loader 0.20.1 和仓库自带的 Gradle Wrapper。将 JAVA_HOME 指向 Java 25，IDE 中的 Gradle JVM 也选用 Java 25。

```sh
./gradlew clean build
./gradlew runClient
```

构建产物位于 `build/libs/u0addons-0.1.0.jar`。启动开发客户端后在 `run/logs/latest.log` 中搜索 `U0addons client initialized`。首次运行需下载游戏资源。

## 开发与审查

- [开发约定](AGENTS.md)
- [功能边界和提交前自检](REMINDS.md)
- [第三方来源档案](THIRD_PARTY.md)
