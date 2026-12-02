package ru.study.chain.strategy;

import org.example.casino.BalanceManager;
import org.example.casino.InMemoryGameHistory;
import org.example.casino.RoundResult;
import org.example.casino.Tiket;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class RegularVisitorStrategyTest {
    private final RegularVisitorStrategy strategy = new RegularVisitorStrategy();

    @Test
    void hasTheVariantName() {
        assertEquals("Постоянный посетитель", strategy.getName());
    }

    @Test
    void givesTwoCoinsOnEveryFifthCompletedRound() {
        InMemoryGameHistory history = new InMemoryGameHistory();
        int total = 0;
        for (int i = 1; i <= 16; i++) {
            RoundResult current = round(i, "putilin.pouches", i % 2 == 0);
            history.add(current);
            int bonus = strategy.calculateBonus(current, history);
            assertEquals(i == 5 || i == 10 || i == 15 ? 2 : 0, bonus, "Раунд " + i);
            total += bonus;
        }
        assertEquals(6, total);
    }

    @Test
    void countsRoundsAcrossDifferentMachines() {
        InMemoryGameHistory history = new InMemoryGameHistory();
        String[] machines = {"putilin.pouches", "barkalov.orbita", "chernixa.ludka", "larin.threerows", "barkalov.lotto536"};
        for (int i = 0; i < machines.length; i++) {
            RoundResult current = round(i + 1, machines[i], false);
            history.add(current);
            assertEquals(i == 4 ? 2 : 0, strategy.calculateBonus(current, history));
        }
    }

    @Test
    void countsCompletedRoundsRatherThanTheirIds() {
        InMemoryGameHistory history = new InMemoryGameHistory();
        long[] ids = {5, 10, 35, 101, 209};
        for (int i = 0; i < ids.length; i++) {
            RoundResult current = round(ids[i], "any.machine", true);
            history.add(current);
            assertEquals(i == 4 ? 2 : 0, strategy.calculateBonus(current, history));
        }
    }

    @Test
    void countsFreeRoundsAndDoesNotDependOnWins() {
        for (RoundResult.Outcome outcome : RoundResult.Outcome.values()) {
            InMemoryGameHistory history = new InMemoryGameHistory();
            for (int i = 1; i <= 5; i++) {
                RoundResult current = new RoundResult(i, "any.machine", 0, 0, outcome);
                history.add(current);
                assertEquals(i == 5 ? 2 : 0, strategy.calculateBonus(current, history));
            }
        }
    }

    @Test
    void ignoresRoundsThatAreNotTheLastCompletedRound() {
        InMemoryGameHistory history = new InMemoryGameHistory();
        RoundResult first = round(1, "a", false);
        assertEquals(0, strategy.calculateBonus(first, history));
        history.add(first);
        for (int i = 2; i <= 5; i++) history.add(round(i, "a", false));
        assertEquals(0, strategy.calculateBonus(first, history));
        assertEquals(0, strategy.calculateBonus(round(6, "a", true), history));
    }

    @Test
    void startsCountingAgainWithANewSession() {
        InMemoryGameHistory firstSession = new InMemoryGameHistory();
        for (int i = 1; i <= 5; i++) firstSession.add(round(i, "a", false));
        assertEquals(2, strategy.calculateBonus(firstSession.lastRound().orElseThrow(), firstSession));
        InMemoryGameHistory secondSession = new InMemoryGameHistory();
        RoundResult first = round(6, "b", true);
        secondSession.add(first);
        assertEquals(0, strategy.calculateBonus(first, secondSession));
    }

    @Test
    void onlyCalculatesTheBonusWithoutChangingBalanceOrHistory() {
        BalanceManager balance = BalanceManager.getInstance();
        int coins = balance.getCoins();
        var tickets = Arrays.stream(Tiket.values()).map(balance::getTickets).toList();
        InMemoryGameHistory history = new InMemoryGameHistory();
        for (int i = 1; i <= 5; i++) history.add(round(i, "a", true));
        var before = history.rounds();
        assertEquals(2, strategy.calculateBonus(before.getLast(), history));
        assertEquals(2, strategy.calculateBonus(before.getLast(), history));
        assertEquals(coins, balance.getCoins());
        assertEquals(tickets, Arrays.stream(Tiket.values()).map(balance::getTickets).toList());
        assertEquals(before, history.rounds());
    }

    @Test
    void rejectsMissingArguments() {
        assertThrows(NullPointerException.class, () -> strategy.calculateBonus(null, new InMemoryGameHistory()));
        assertThrows(NullPointerException.class, () -> strategy.calculateBonus(round(1, "a", false), null));
    }

    private static RoundResult round(long id, String machine, boolean win) {
        return new RoundResult(id, machine, 1, win ? 3 : 0,
                win ? RoundResult.Outcome.WIN : RoundResult.Outcome.LOSS);
    }
}
