package dev.u0addons.puzzle;

import com.github.noamm9.utils.dungeons.DungeonListener;
import com.github.noamm9.utils.dungeons.map.core.RoomType;
import com.github.noamm9.utils.dungeons.map.handlers.DungeonScanner;
import com.github.noamm9.utils.dungeons.map.utils.ScanUtils;
import com.github.noamm9.utils.location.LocationUtils;
import com.github.noamm9.utils.location.WorldType;
import dev.u0addons.config.ConfigStore;
import dev.u0addons.config.Setting;
import dev.u0addons.hud.HudWidget;
import dev.u0addons.module.Feature;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import java.util.*;
import static dev.u0addons.puzzle.PuzzleSkippedDetector.*;

public final class NaPuzzleFeature implements Feature {
    private final Setting<Boolean> showReason;
    private PuzzleSession session;
    private Object run;

    public static Feature create(ConfigStore config, String version) {
        return "1.3.7".equals(version) ? new NaPuzzleFeature(config) : null;
    }

    private NaPuzzleFeature(ConfigStore config) {
        showReason = Setting.toggle(config, "puzzle.reason", "显示触发原因", true);
    }

    public List<Setting<?>> settings() { return List.of(showReason); }
    public List<HudWidget> widgets() { return List.of(); }
    public void stop() { clearWorld(); }
    public void clearWorld() { run = null; session = null; }

    public void tick() {
        var mc = Minecraft.getInstance();
        var dungeon = DungeonListener.INSTANCE;
        var start = dungeon.getDungeonStartTime();
        if (mc.level == null || mc.player == null || LocationUtils.world != WorldType.Catacombs
            || LocationUtils.inBoss || start == null || !dungeon.getDungeonStarted() || dungeon.getDungeonEnded()) {
            clearWorld();
            return;
        }
        if (run != start) {
            run = start;
            session = new PuzzleSession();
        }
        var scanner = DungeonScanner.INSTANCE;
        var rooms = scanner.getUniqueRooms();
        if (!rooms.containsKey("Water Board") || !mc.player.isAlive()) {
            session.gap();
            return;
        }
        var edges = new HashSet<List<String>>();
        boolean complete = scanner.getHasScanned();
        for (var door : scanner.getDoorTiles()) {
            var ends = door.getRoomTiles();
            if (ends.size() != 2) { complete = false; continue; }
            var a = ends.getFirst().getUniqueRoom();
            var b = ends.getLast().getUniqueRoom();
            if (a == null || b == null) { complete = false; continue; }
            if (a != b) edges.add(List.of(a.getName(), b.getName()));
        }
        String entrance = null;
        var states = new HashMap<String, State>();
        for (var room : rooms.values()) {
            if (room.getData().getType() == RoomType.ENTRANCE) entrance = room.getName();
            states.put(room.getName(), switch (room.getMainRoom().getState()) {
                case CLEARED -> State.WHITE;
                case GREEN -> State.GREEN;
                case DISCOVERED -> State.OPEN;
                case FAILED -> State.FAILED;
                default -> State.UNKNOWN;
            });
        }
        var positions = new HashMap<String, PuzzleSession.Position>();
        for (var mate : dungeon.getDungeonTeammatesNoSelf()) {
            var entity = mate.getEntity();
            if (mate.isDead() || entity == null || entity == mc.player || !entity.isAlive()
                || mc.level.getEntity(entity.getId()) != entity || !mate.getName().equals(entity.getGameProfile().name())) continue;
            var room = ScanUtils.INSTANCE.getRoomFromPos(entity.position());
            if (room == null || rooms.get(room.getName()) != room) continue;
            positions.put(mate.getName(), new PuzzleSession.Position(room.getName(), entity.getId(), entity.getX(), entity.getZ()));
        }
        var layout = new PuzzleSession.Layout(entrance, edges, complete && entrance != null);
        for (var notice : session.update(System.nanoTime()/1_000_000, layout, states, positions)) {
            String detail = notice.reason() == Reason.STAY ? "停留至少 5 秒后离开" : "离开时分支已清";
            mc.gui.chatListener().handleSystemMessage(Component.literal("[U0] " + notice.player() + " 疑似跳过水房"
                + (showReason.get() ? "（" + detail + "）" : "")), false);
        }
    }
}
