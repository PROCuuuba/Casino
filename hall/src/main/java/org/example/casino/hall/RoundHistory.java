package org.example.casino.hall;

import org.example.casino.RoundResult;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

final class RoundHistory {
    record Entry(RoundResult round, String machineTitle, LocalDateTime time, int bonus) { }
    record Totals(int rounds, long bets, long prizes, long bonuses) { }

    private final Map<Long, Entry> entries = new LinkedHashMap<>();
    private final Map<String, String> titles;
    private final Clock clock;

    RoundHistory(Map<String, String> titles) {
        this(titles, Clock.systemDefaultZone());
    }

    RoundHistory(Map<String, String> titles, Clock clock) {
        this.titles = Map.copyOf(titles);
        this.clock = Objects.requireNonNull(clock);
    }

    synchronized boolean add(RoundResult round, int bonus) {
        Objects.requireNonNull(round);
        if (bonus < 0) throw new IllegalArgumentException("Бонус не может быть отрицательным");
        if (entries.containsKey(round.roundId())) return false;
        entries.put(round.roundId(), new Entry(round, machineTitle(round.machineId()),
                LocalDateTime.now(clock), bonus));
        return true;
    }

    String machineTitle(String id) {
        return titles.getOrDefault(id, id);
    }

    synchronized List<Entry> entries() {
        return List.copyOf(entries.values());
    }

    synchronized Totals totals() {
        long bets = 0;
        long prizes = 0;
        long bonuses = 0;
        for (Entry entry : entries.values()) {
            bets += entry.round().bet();
            prizes += entry.round().prize();
            bonuses += entry.bonus();
        }
        return new Totals(entries.size(), bets, prizes, bonuses);
    }
}
