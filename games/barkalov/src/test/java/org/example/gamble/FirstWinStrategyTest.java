package org.example.gamble;

import org.example.casino.Tiket;
import org.example.gamble.strategy.FirstWinStrategy;
import org.example.gamble.strategy.GameCoordinator;
import org.example.gamble.strategy.HallRoundResult;
import org.example.gamble.strategy.HallStrategy;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.example.gamble.strategy.HallRoundResult.Outcome.FREE_ROUND;
import static org.example.gamble.strategy.HallRoundResult.Outcome.LOSS;
import static org.example.gamble.strategy.HallRoundResult.Outcome.WIN;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FirstWinStrategyTest {
    private static final String BAGS = Tiket.BARKALOV.id;
    private static final String OTHER = Tiket.MOGILEVTSEV.id;

    private final AtomicInteger coins = new AtomicInteger();
    private final HallStrategy strategy = new FirstWinStrategy();
    private final GameCoordinator coordinator = new GameCoordinator(strategy, coins::addAndGet);

    @Test
    void paysForTheFirstWinAfterOtherOutcomes() {
        assertEquals(0, coordinator.completeRound(round(BAGS, LOSS)));
        assertEquals(0, coordinator.completeRound(round(BAGS, FREE_ROUND)));
        assertEquals(0, coins.get());
        assertEquals(3, coordinator.completeRound(round(BAGS, WIN)));
        assertEquals(3, coins.get());
    }

    @Test
    void ignoresDuplicateResultsAndFurtherWinsOnAnyMachine() {
        var firstWin = round(OTHER, WIN);

        assertEquals(3, coordinator.completeRound(firstWin));
        assertEquals(0, coordinator.completeRound(firstWin));
        assertEquals(0, coordinator.completeRound(round(BAGS, WIN)));
        assertEquals(3, coins.get());
        assertEquals(2, coordinator.history().size());
    }

    @Test
    void aWinInAFreeRoundCanEarnTheBonus() {
        var win = new HallRoundResult(UUID.randomUUID(), BAGS, 0, 3, WIN);
        assertEquals(3, coordinator.completeRound(win));
        assertEquals(3, coins.get());
        assertEquals(0, coordinator.completeRound(round(BAGS, WIN)));
    }

    @Test
    void aNewSessionCanEarnTheBonusAgain() {
        assertEquals(3, coordinator.completeRound(round(BAGS, WIN)));

        AtomicInteger newCoins = new AtomicInteger();
        GameCoordinator newSession = new GameCoordinator(strategy, newCoins::addAndGet);
        assertEquals(3, newSession.completeRound(round(BAGS, WIN)));
        assertEquals(3, newCoins.get());
    }

    private static HallRoundResult round(String machineId, HallRoundResult.Outcome outcome) {
        return new HallRoundResult(UUID.randomUUID(), machineId, 1, outcome == WIN ? 3 : 0, outcome);
    }
}
