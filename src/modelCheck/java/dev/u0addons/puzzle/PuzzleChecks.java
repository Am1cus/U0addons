package dev.u0addons.puzzle;

import java.util.List;

public final class PuzzleChecks {
    private static final String MAP = """
        path D F A B W
        path F C
        start W D
        state W OPEN
        state A WHITE
        state B GREEN
        state C OPEN
        """;
    private static final String RETURN = """
        at 0 P F
        at 1 P A
        at 2 P B
        at 3 P A
        at 4 P F
        """;
    private static final String ENTER = "at 0 P B\nat 100 P W\n";
    private static final String ROUTE = "4 ms  P  Skip  路线清完";
    private static final String STAY = "5100 ms  P  Skip  水房停留";

    private static void check(String name, String script, String... expected) {
        var actual = PuzzleReplay.replay(script.lines().toList());
        if (!actual.equals(List.of(expected))) {
            throw new AssertionError(name + " expected " + List.of(expected) + " got " + actual);
        }
    }

    public static void run() {
        PuzzleSampleChecks.run();
        check("other branch open", MAP + RETURN + "at 5 P C", ROUTE);
        check("other branch cleared", MAP + "state C WHITE\n" + RETURN, ROUTE);
        check("first room open", MAP + "state A OPEN\n" + RETURN);
        check("last room open", MAP + "state B OPEN\n" + RETURN);
        check("unknown room", MAP + "state A UNKNOWN\n" + RETURN);
        check("missing state", MAP.replace("state B GREEN", "") + RETURN);
        check("both white", MAP + "state B WHITE\n" + RETURN, ROUTE);
        check("turned early", MAP + "at 0 P F\nat 1 P A\nat 2 P F");
        check("still on branch", MAP + "at 0 P B\nat 1 P A");
        check("jumped a door", MAP + "at 0 P B\nat 1 P F");
        check("late clear", MAP + "state A OPEN\n" + RETURN + "state A WHITE\nat 5 P A\nat 6 P F");
        check("entrance boundary", MAP.replace("path F C", "").replace("start W D", "start W F") + RETURN, ROUTE);
        check("one room", MAP.replace("A B W", "B W") + "at 0 P F\nat 1 P B\nat 4 P F", ROUTE);
        check("adjacent fork", MAP.replace("A B W", "W") + "at 0 P F\nat 1 P W\nat 4 P F");
        check("missing door", MAP.replace("D F A B W", "A B W") + RETURN);
        check("ambiguous water", "path X W\n" + MAP + RETURN);
        check("threshold", MAP + ENTER + "at 5100 P B", STAY);
        check("independent stay", MAP + "state A OPEN\n" + ENTER + "at 5100 P B", STAY);
        check("no route required", MAP.replace("A B W", "W") + "at 0 P F\nat 100 P W\nat 5100 P F", STAY);
        check("short", MAP + ENTER + "at 5099 P B");
        check("no exit", MAP + ENTER + "at 6000 P W");
        check("already inside", MAP + "at 0 P W\nat 6000 P B");
        check("two visits", MAP + ENTER + "at 3100 P B\nat 3200 P W\nat 6200 P B");
        check("duplicate", MAP + ENTER + "at 4000 P W\nat 5100 P B", STAY);
        check("clock rollback", MAP + ENTER + "at 6000 P W\nat 5100 P B");
        check("short stay then leave branch", MAP + ENTER + "at 200 P B\nat 300 P A\nat 400 P F",
            "400 ms  P  Skip  路线清完");
        check("interrupted", MAP + ENTER + "gap P\nat 5100 P B");
        check("teleport", MAP + ENTER + "at 5100 P A\nat 5200 P F");
        check("gap on return", MAP + "at 0 P B\ngap P\nat 1 P A\nat 4 P F");
        check("two players", MAP + ENTER + "at 200 Q B\nat 300 Q W\nat 5100 P B\nat 5400 Q B",
            STAY, "5400 ms  Q  Skip  水房停留");
        check("one report", MAP + ENTER + "at 5100 P B\nat 5200 P A\nat 5300 P F", STAY);
        check("new run", MAP + RETURN + "start W D\nstate W OPEN\n" + ENTER + "at 5100 P B", ROUTE, STAY);
        for (String state : List.of("WHITE", "GREEN", "UNKNOWN", "FAILED")) {
            String update = "state W " + state + "\n";
            check("route " + state, MAP + update + RETURN);
            check("stay " + state, MAP + ENTER + update + "at 5100 P B");
        }
        System.out.println("Puzzle replay checks passed");
    }
}
