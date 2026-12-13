package dev.u0addons.puzzle;

import java.util.*;
import static dev.u0addons.puzzle.PuzzleSkippedDetector.*;

final class PuzzleSession {
    record Position(String room, int entity, double x, double z) {}
    record Layout(String entrance, Set<List<String>> edges, boolean complete) {}
    record Notice(String player, Reason reason) {}

    private final Set<String> notified = new HashSet<>();
    private Map<String, Position> previous = Map.of();
    private PuzzleSkippedDetector detector;
    private Layout layout;
    private long lastSample;

    void gap() {
        previous = Map.of();
        detector = null;
    }

    List<Notice> update(long now, Layout next, Map<String, State> states, Map<String, Position> players) {
        if (now < lastSample || now - lastSample > 250) gap();
        if (detector == null || !next.equals(layout)) {
            layout = next;
            var replacement = new PuzzleSkippedDetector("Water Board", next.entrance(), List.copyOf(next.edges()));
            if (detector != null) replacement.carryVisits(detector);
            detector = replacement;
        }
        lastSample = now;
        detector.replaceStates(states);
        for (var id : previous.keySet()) if (!players.containsKey(id)) detector.interrupt(id);
        var notices = new ArrayList<Notice>();
        players.forEach((id, pos) -> {
            if (notified.contains(id)) return;
            var old = previous.get(id);
            if (old != null && (old.entity() != pos.entity() || Math.hypot(pos.x()-old.x(), pos.z()-old.z()) > 8)) {
                detector.interrupt(id);
            }
            detector.sample(id, pos.room(), now, layout.complete()).ifPresent(reason -> {
                notified.add(id);
                notices.add(new Notice(id, reason));
            });
        });
        previous = Map.copyOf(players);
        return notices;
    }
}
