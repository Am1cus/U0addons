# 设置菜单本地验收

2026-12-20 · 基线 ebb1111 后工作区 · Minecraft 26.3 · Fabric Loader 0.20.1 · Fabric API 0.165.0+26.3 · JBR 25.0.2 · Apple M2

[主菜单](menu.png) · [外观](appearance.png) · [关闭动画与模糊](effects-off.png) · [搜索](search.png) · [模糊强度](blur.png) · [自定义按钮](buttons.png) · [紧凑列表](compact.png)

## 操作与结果

在临时项目副本通过 Loom runClient 打开单人存档副本。临时测试入口创建 HudMenuScreen，通过 Screen 的点击、松开、滚动、拖选与按键方法操作控件，调用游戏截图接口。未把测试入口加入交付包。600×360 为中文环境、GUI 缩放 3，320×240 为英文环境、缩放 4，均为 GUI 逻辑尺寸。测试使用 Minecraft 的 OpenGL 4.1 Metal 后端。

| 检查 | 结果 |
| --- | --- |
| 主窗口和布局 | 实测宽屏双栏、紧凑列表和详情、全部分类文字、Health 预览、右侧滚动与选项面板。紧凑布局截图来自中间轮次，右上角为原版新手提示。菜单文案沿用现有中英文混排。 |
| 材质 | 同一场景实测动画、模糊的四种组合。关闭模糊时不请求 GUI 模糊层。强度 50% 时半径为 5，调至 75% 后当前帧半径为 8。关闭按钮、ESC 分别回到游戏。 |
| 外观持久化 | 选择 #87BFFF 后重开菜单保留颜色，恢复默认返回 #65E4CD。模型检查另用临时文件重载开关、强调色，验证重置不影响 mask.color，并对照不同时间步、速度与弹簧反向连续性。 |
| 滚动与输入 | 滚至侧栏末尾再过滤为 Health，列表立即显示单条结果。以文本宽度拖选得到 He。复查 U0-030 至 U0-032 的裁剪和刷新路径。 |
| 子页 | 进入 HUD 布局、背景页、Quick Navigation、自定义按钮列表、添加并编辑 Garden、物品选择和滚动。编辑页没有锚点及关屏控件，草稿复位保留旧值。Health 图标在前轮从左切换为右，重启后读到 RIGHT，因此复跑时按“左”查找未命中，按“右”可正常打开。 |
| 成品 | JBR 25 下运行 ./gradlew --offline clean build 成功。内置模型检查和打包注册检查通过，ZIP 完整性通过，JAR 包含 Appearance、Motion、Glass、图标及九宫格元数据，无临时入口或模型检查类。 |

## 渲染取舍

使用原版 GUI 图集、输入控件和全屏 GPU 后处理。当前帧采用原版整数半径，开关动画期间分级变化。原版管理目标、着色器、尺寸变化及资源释放。未单独分配降采样缓冲、引入额外的局部遮罩管线或修改玩家全局模糊选项。普通控件使用统一动效，原版物品和实际导航预览沿用游戏渲染。子页面返回复用父页面入场，HUD 拖动坐标保持原始比例。详见[第三方来源](../../THIRD_PARTY.md)。

## 单项审查

- 变更范围为 0.5.0 后设置 UI。仅处理菜单打开时的本地配置、原有预览和玩家可见画面，属于客户端显示。
- 独立审查 Agent review 检查源码、贴图元数据和 26.3 原版输入调用，报告 U0-031、U0-032，修复后差异复核通过。
- 预期设置操作不引入额外发包。未改网络、游戏容器、实际命令路径、事件注册或 Mixin。导航预览使用空回调，交互只委派一次。此为代码路径结论，未做网络抓包。
- 未覆盖实服、多模组竞争、全屏、运行中热重载、Vulkan、全部资源包与极端窗口组合。未做帧时间基准或真实文件对话框选择测试。

测试包保留 0.5.0 版本标识，未发布。SHA-256 为 `62cf6e307a53da71d5df4f468ee87e3fcf0f8c6b6a4cef92045b493e05344eb9`。

## v0.6.0 正式版

2026-12-20。沿用本批菜单单人实测。正式版只更新 Gradle 版本与菜单品牌提示中的版本号。重新执行 clean build，模型与成品注册检查全部通过，JAR 元数据为 0.6.0。已检查压缩包、NEU-LICENSE、Skyblocker COPYING、COPYING.LESSER 与 NOTICE，配套提供同版源码 ZIP。

复核 [Hypixel Allowed Modifications](https://support.hypixel.net/hc/en-us/articles/6472550754962-Hypixel-Allowed-Modifications) 与 [SkyBlock Rules](https://support.hypixel.net/hc/en-us/articles/4508088842898-Hypixel-SkyBlock-Rules)。新菜单只改变已有信息的视觉呈现，不新增自动操作。旧版快捷指令及自动归因风险沿用原披露。

- JAR SHA-256 `1554ecfae94cfd230b4a1db389f7b618ef9fafa78348383f21482465a0e5e59b`
- 源码 ZIP SHA-256 `c6cb48eaa6561ea44782e082b699173bed3963bfdb3591bd060528503dd1958f`
