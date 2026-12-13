package dev.u0addons.puzzle;

import java.util.*;
import static dev.u0addons.puzzle.PuzzleSession.*;
import static dev.u0addons.puzzle.PuzzleSkippedDetector.*;

final class PuzzleSampleChecks {
    private static final String W = "Water Board";
    private static final Set<List<String>> EDGES = Set.of(
        List.of("D","F"), List.of("F","C"), List.of("F","A"), List.of("A","B"), List.of("B",W));
    private static final Layout MAP = new Layout("D", EDGES, true);
    private static final Layout PARTIAL = new Layout("D", EDGES, false);
    private static final Map<String,State> STATES = Map.of(W, State.OPEN, "A", State.WHITE, "B", State.GREEN);

    private static Map<String,Position> player(String room) {
        return Map.of("P", new Position(room, 1, 0, 0));
    }

    private static void expect(List<Notice> got, Reason... reasons) {
        var wanted = Arrays.stream(reasons).map(r -> new Notice("P", r)).toList();
        if (!got.equals(wanted)) throw new AssertionError("expected " + wanted + ", got " + got);
    }

    private static PuzzleSession stay(long duration) {
        var session = new PuzzleSession();
        expect(session.update(0, MAP, STATES, player("B")));
        for (long t=50; t<50+duration; t+=100) expect(session.update(t, MAP, STATES, player(W)));
        expect(session.update(50+duration, MAP, STATES, player(W)));
        return session;
    }

    static void run() {
        expect(stay(4999).update(5100, MAP, STATES, player("B")));
        expect(stay(5000).update(5100, MAP, STATES, player("B")), Reason.STAY);
        expect(stay(5000).update(5301, MAP, STATES, player("B")));
        expect(stay(5000).update(5100, MAP, STATES, Map.of("P", new Position("B", 2, 0, 0))));
        expect(stay(5000).update(5100, MAP, STATES, Map.of("P", new Position("B", 1, 12, 0))));
        expect(stay(5000).update(5100, MAP, Map.of(W, State.GREEN), player("B")));
        var gap = stay(5000);
        gap.update(5100, MAP, STATES, Map.of());
        expect(gap.update(5150, MAP, STATES, player("B")));

        var other = new HashSet<>(EDGES);
        other.add(List.of("C", "X"));
        var changed = new Layout("D", other, true);
        var session = stay(4900);
        expect(session.update(5050, changed, STATES, player(W)));
        expect(session.update(5100, changed, STATES, player("B")), Reason.STAY);
        session.gap();
        expect(session.update(5200, MAP, STATES, player("B")));
        expect(session.update(5250, MAP, STATES, player("A")));
        expect(session.update(5300, MAP, STATES, player("F")));

        for (var map : List.of(MAP, PARTIAL)) {
            var branch = new PuzzleSession();
            expect(branch.update(0, map, STATES, player("B")));
            expect(branch.update(50, map, STATES, player("A")));
            var exit = branch.update(100, map, STATES, player("F"));
            if (map.complete()) expect(exit, Reason.ROUTE);
            else expect(exit);
        }
        System.out.println("Puzzle sample checks passed");
    }
}
