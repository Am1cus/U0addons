# 水房 Skip 的两条判定规则

> 本文保留前期研究结论。当前交付范围见[正式版验收](verification.md)和[发布说明](release.md)。

2026-12-13 · [研究记录](research.md) · U0-010 · [Java 离线回放与验收](verification.md)

Skip 在这里指满足用户定义的行为条件，不推断动机。两条规则取“或”。水房已完成时都不触发。失败红叉、未知状态先单列，不归为主动跳过。

## 从 NA 头像能读出什么

- [MapRenderer 第 297–341 行](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/features/impl/dungeon/map/MapRenderer.kt#L297-L341)将 CLEARED 画白勾、GREEN 画绿勾，头像中心取 animatedPos()。按至少白勾算清完，绿勾也满足。无需识别贴图。
- [MapUpdater 第 52–119 行](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/map/handlers/MapUpdater.kt#L52-L119)优先用存活实体的渲染位置，否则使用地图坐标或插值。队友装饰丢失时可能保留旧坐标。头像在水房停了 5 秒，也可能只是最后一次有效更新在水房。不能按绘制帧数计时。
- [DungeonTree 第 86–99 行](https://github.com/Noamm9/NoammAddons/blob/8c11e4f0d6e33fe12cec7bbc55f852c343d69df8/src/main/kotlin/com/github/noamm9/utils/dungeons/map/handlers/DungeonTree.kt#L86-L99)按门连接独立房间，没有定义“附近”的截止点。整张图的连通分量会把远处分支一起计入。

## 分支范围和触发时刻

假设 F 是最近的岔路口，A、B 是需要清理的房间，W 是水房。图中横线和竖线均表示门。

```text
      C
      |
D ─── F ─── A ─── B ─── W
```

1. **路线条件**。暂定从 W 沿门回溯到首个岔路或入口为止，检查 A、B，不含边界 F、其他分支 C/D 和 W 自身。多格房间只算一次。玩家到过 B，随后从 A 退回 F 时检查。A、B 此时都已清完且 W 明确未完成才命中。只有 B 白勾不够。未到 B、仍在清房、路径不完整或没有可检查房间时不触发。之后别人补清 A 不追溯点名。
2. **停留条件**。同一玩家单次从进入 W 到正常离开 W，连续至少 5000 ms，离开时 W 仍未完成即命中。与 A、B 的状态无关。恰好 5 秒算，仍在房内不算。多次进入分别计时。失联、身份变化、死亡、传送或位置来源切换导致边界不明时丢弃这段计时。若两条先后满足，同一人同一局同一水房只记一次。

**已确认的案例**　玩家清完 A、B，未做 W，返回 F 后去清 C，算 Skip。C 是否清完不影响判定。离线模型在返回 F 时检查，不必等到 C 清完。若 W 直接与 F 相连，是否检查 F 仍待定。

## 可执行的离线判定

每次调用代表一个已核实的离开事件。路线输入为事先确定的房间状态，时长为单次连续观察的可信下限。缺失证据用 None，返回空表示不产生提示。示例不读取游戏或保存人员轨迹。

```python
def classify(water, route=None, *, left_branch_via_b=False, exit_ms=None):
    if water != "UNSOLVED":
        return None
    if exit_ms is not None and exit_ms >= 5000:
        return "停留"
    if left_branch_via_b and route and all(
        state in {"CLEARED", "GREEN"} for state in route
    ):
        return "路线"
    return None

done = ["CLEARED", "GREEN"]
open_room = ["DISCOVERED", "CLEARED"]
assert classify("UNSOLVED", done, left_branch_via_b=True) == "路线"
assert classify("UNSOLVED", open_room, left_branch_via_b=True) is None
assert classify("UNSOLVED", [], left_branch_via_b=True) is None
assert classify("UNSOLVED", [None, "GREEN"], left_branch_via_b=True) is None
assert classify("UNSOLVED", done) is None
assert classify("UNSOLVED", open_room, exit_ms=5000) == "停留"
assert classify("UNSOLVED", exit_ms=4999) is None
assert classify("UNSOLVED", exit_ms=6000) == "停留"
assert classify("UNSOLVED", exit_ms=None) is None
assert classify("GREEN", done, left_branch_via_b=True, exit_ms=7000) is None
assert classify("FAILED", exit_ms=7000) is None
assert classify("UNKNOWN", done, left_branch_via_b=True) is None

# 上图的固定样例。C 在另一支，回到 F 时只取 A、B。
def return_to_f(rooms):
    return classify(rooms["W"], [rooms["A"], rooms["B"]], left_branch_via_b=True)

rooms = dict(A="CLEARED", B="CLEARED", C="DISCOVERED", W="UNSOLVED")
assert return_to_f(rooms) == "路线"
assert return_to_f(dict(rooms, C="GREEN")) == "路线"
assert return_to_f(dict(rooms, B="DISCOVERED", C="GREEN")) is None
```

这 15 个断言只检验条件组合，不验证如何取得路径、身份和时长。即使条件成立，原版仍未直接显示某人的 Skip 标签。沿用[规则审查](research.md#原版可见时机与规则)，不将 NA 数据源或实时点名逻辑接入客户端。
