package org.example.casino.hall;

import org.example.casino.RoundResult;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RoundHistoryTest {
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-02T12:30:45Z"), ZoneOffset.UTC);

    @Test
    void startsWithEmptySession() {
        RoundHistory history = new RoundHistory(Map.of(), clock);
        assertTrue(history.entries().isEmpty());
        assertEquals(new RoundHistory.Totals(0, 0, 0, 0), history.totals());
    }

    @Test
    void storesRoundsFromDifferentGamesWithNamesTimeAndBonus() {
        RoundHistory history = new RoundHistory(Map.of("a", "Рулетка", "b", "Орбита"), clock);
        RoundResult first = round(1, "a", 10, 20);
        RoundResult second = round(2, "b", 1, 0);
        assertTrue(history.add(first, 3));
        assertTrue(history.add(second, 0));
        assertEquals(first, history.entries().getFirst().round());
        assertEquals("Рулетка", history.entries().getFirst().machineTitle());
        assertEquals("Орбита", history.entries().getLast().machineTitle());
        assertEquals(LocalDateTime.of(2026, 12, 2, 12, 30, 45), history.entries().getFirst().time());
        assertEquals(new RoundHistory.Totals(2, 11, 20, 3), history.totals());
    }

    @Test
    void ignoresDuplicateIdsWithoutChangingTheOriginalEntry() {
        RoundHistory history = new RoundHistory(Map.of(), clock);
        history.add(round(1, "a", 10, 20), 2);
        assertFalse(history.add(round(1, "b", 100, 500), 50));
        assertEquals("a", history.entries().getFirst().machineTitle());
        assertEquals(new RoundHistory.Totals(1, 10, 20, 2), history.totals());
    }

    @Test
    void returnsAnImmutableSnapshot() {
        RoundHistory history = new RoundHistory(Map.of(), clock);
        history.add(round(1, "unknown.game", 0, 0), 0);
        var snapshot = history.entries();
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        history.add(round(2, "a", 1, 0), 0);
        assertEquals(1, snapshot.size());
        assertEquals(2, history.entries().size());
        assertEquals("unknown.game", snapshot.getFirst().machineTitle());
    }

    @Test
    void totalsUseLongValuesAndKeepTicketsSeparateFromCoins() {
        RoundHistory history = new RoundHistory(Map.of(), clock);
        history.add(round(1, "a", Integer.MAX_VALUE, Integer.MAX_VALUE), Integer.MAX_VALUE);
        history.add(round(2, "b", Integer.MAX_VALUE, Integer.MAX_VALUE), Integer.MAX_VALUE);
        long total = 2L * Integer.MAX_VALUE;
        assertEquals(new RoundHistory.Totals(2, total, total, total), history.totals());
    }

    @Test
    void rejectsInvalidEntriesWithoutChangingHistory() {
        RoundHistory history = new RoundHistory(Map.of(), clock);
        assertThrows(NullPointerException.class, () -> history.add(null, 0));
        assertThrows(IllegalArgumentException.class, () -> history.add(round(1, "a", 1, 2), -1));
        assertTrue(history.entries().isEmpty());
    }

    private static RoundResult round(long id, String game, int bet, int prize) {
        return new RoundResult(id, game, bet, prize,
                prize > bet ? RoundResult.Outcome.WIN : RoundResult.Outcome.LOSS);
    }
}
