package dev.u0addons.puzzle;

import java.util.*;

/** One run and one water room. Samples and exact door crossings use different time bounds. */
final class PuzzleSkippedDetector {
    enum State { UNKNOWN, OPEN, WHITE, GREEN, FAILED }
    enum Reason { ROUTE, STAY }

    private record Visit(String room, long since, long lastSeen, boolean enteredWater, boolean reachedLastRoom) {}

    private final String water;
    private final Map<String, Set<String>> doors = new HashMap<>();
    private final List<String> branch = new ArrayList<>(); // nearest to water first
    private final String boundary;
    private final Map<String, State> states = new HashMap<>();
    private final Map<String, Visit> visits = new HashMap<>();
    private final Set<String> reported = new HashSet<>();

    PuzzleSkippedDetector(String water, String entrance, List<List<String>> paths) {
        this.water = water;
        for (var path : paths) {
            for (int i = 1; i < path.size(); i++) {
                String a = path.get(i - 1), b = path.get(i);
                doors.computeIfAbsent(a, k -> new HashSet<>()).add(b);
                doors.computeIfAbsent(b, k -> new HashSet<>()).add(a);
            }
        }
        boundary = traceBranch(entrance);
    }

    private String traceBranch(String entrance) {
        var exits = doors.getOrDefault(water, Set.of());
        if (exits.size() != 1) return null;
        String previous = water, room = exits.iterator().next();
        while (!room.equals(entrance)) {
            var next = doors.get(room);
            if (next.size() > 2) return room;
            if (next.size() < 2) return null;
            branch.add(room);
            String back = previous;
            previous = room;
            room = next.stream().filter(r -> !r.equals(back)).findFirst().orElseThrow();
        }
        return room;
    }

    void state(String room, State value) {
        states.put(room, value);
    }

    void carryVisits(PuzzleSkippedDetector old) {
        if (!Objects.equals(doors.get(water), old.doors.get(water))) return;
        boolean sameBranch = branch.equals(old.branch) && Objects.equals(boundary, old.boundary);
        old.visits.forEach((id, visit) -> {
            if (sameBranch || visit.enteredWater()) visits.put(id, visit);
        });
    }

    void replaceStates(Map<String, State> current) {
        states.clear();
        states.putAll(current);
    }

    void interrupt(String player) {
        visits.remove(player);
    }

    // The first observation establishes location only. A gap must be marked explicitly.
    Optional<Reason> arrive(String player, String room, long ms) {
        return observe(player, room, ms, false, true);
    }

    Optional<Reason> sample(String player, String room, long ms, boolean complete) {
        return observe(player, room, ms, true, complete);
    }

    private Optional<Reason> observe(String player, String room, long ms, boolean sampled, boolean complete) {
        if (reported.contains(player)) return Optional.empty();
        var old = visits.get(player);
        if (old != null && ms < old.lastSeen()) {
            interrupt(player);
            return Optional.empty();
        }
        if (old != null && old.room().equals(room)) {
            visits.put(player, new Visit(room, old.since(), ms, old.enteredWater(), old.reachedLastRoom()));
            return Optional.empty();
        }
        if (old == null || !doors.getOrDefault(old.room(), Set.of()).contains(room)) {
            visits.put(player, new Visit(room, ms, ms, false, false));
            return Optional.empty();
        }

        boolean atEnd = !branch.isEmpty() && (room.equals(branch.getFirst()) || old.room().equals(branch.getFirst()));
        boolean reached = old.reachedLastRoom() || atEnd;
        boolean leaving = room.equals(boundary) && !branch.isEmpty() && old.room().equals(branch.getLast());
        visits.put(player, new Visit(room, ms, ms, room.equals(water), reached && !leaving));
        if (states.get(water) != State.OPEN) return Optional.empty();

        if (old.enteredWater() && (sampled ? old.lastSeen() : ms) - old.since() >= 5000) {
            return report(player, Reason.STAY);
        }
        if (complete && leaving && reached && branch.stream().allMatch(this::cleared)) {
            return report(player, Reason.ROUTE);
        }
        return Optional.empty();
    }

    private boolean cleared(String room) {
        return states.get(room) == State.WHITE || states.get(room) == State.GREEN;
    }

    private Optional<Reason> report(String player, Reason reason) {
        reported.add(player);
        visits.remove(player);
        return Optional.of(reason);
    }
}
