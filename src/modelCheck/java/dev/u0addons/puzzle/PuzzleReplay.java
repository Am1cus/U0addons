package dev.u0addons.puzzle;

import java.nio.file.*;
import java.util.*;

/** Standalone reader for hand-written, synthetic scenarios. Each file is a fresh run. */
public final class PuzzleReplay {
    public static void main(String[] args) throws Exception {
        for (String file : args) {
            System.out.println(file);
            replay(Files.readAllLines(Path.of(file))).forEach(System.out::println);
        }
    }

    static List<String> replay(List<String> lines) {
        var paths = new ArrayList<List<String>>();
        var results = new ArrayList<String>();
        PuzzleSkippedDetector detector = null;
        for (String line : lines) {
            line = line.strip();
            if (line.isEmpty() || line.startsWith("#")) continue;
            String[] part = line.split("\\s+");
            switch (part[0]) {
                case "path" -> {
                    if (detector != null) throw new IllegalArgumentException("路线须写在 start 之前");
                    paths.add(List.of(part).subList(1, part.length));
                }
                case "start" -> detector = new PuzzleSkippedDetector(part[1], part[2], paths);
                case "state" -> detector.state(part[1], PuzzleSkippedDetector.State.valueOf(part[2]));
                case "gap" -> detector.interrupt(part[1]);
                case "at" -> {
                    long ms = Long.parseLong(part[1]);
                    String player = part[2];
                    detector.arrive(player, part[3], ms).ifPresent(reason ->
                        results.add(ms + " ms  " + player + "  Skip  " +
                            switch (reason) {
                                case STAY -> "水房停留";
                                case ROUTE -> "路线清完";
                            }));
                }
                default -> throw new IllegalArgumentException(line);
            }
        }
        return results;
    }
}
