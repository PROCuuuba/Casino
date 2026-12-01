package org.example.gamble;

import org.example.gamble.strategy.FirstWinStrategy;
import org.example.gamble.strategy.GameCoordinator;
import org.example.gamble.strategy.HallRoundResult;
import org.example.gamble.strategy.HallStrategy;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.example.gamble.strategy.HallRoundResult.Outcome.FREE_ROUND;
import static org.example.gamble.strategy.HallRoundResult.Outcome.LOSS;
import static org.example.gamble.strategy.HallRoundResult.Outcome.WIN;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FirstWinStrategyTest {
    private static final String BAGS = Controller.MACHINE_ID;
    private static final String OTHER = "mogilevtsev.lotto536";

    private final Player player = new Player("Игрок", 0);
    private final HallStrategy strategy = new FirstWinStrategy();
    private final GameCoordinator coordinator = new GameCoordinator(strategy, player::addNumber);

    @Test
    void paysForTheFirstWinAfterOtherOutcomes() {
        assertEquals(0, coordinator.completeRound(round(BAGS, LOSS)));
        assertEquals(0, coordinator.completeRound(round(BAGS, FREE_ROUND)));
        assertEquals(0, player.getNumber());
        assertEquals(3, coordinator.completeRound(round(BAGS, WIN)));
        assertEquals(3, player.getNumber());
    }

    @Test
    void ignoresDuplicateResultsAndFurtherWinsOnAnyMachine() {
        var firstWin = round(OTHER, WIN);

        assertEquals(3, coordinator.completeRound(firstWin));
        assertEquals(0, coordinator.completeRound(firstWin));
        assertEquals(0, coordinator.completeRound(round(BAGS, WIN)));
        assertEquals(3, player.getNumber());
        assertEquals(2, coordinator.history().size());
    }

    @Test
    void aWinInAFreeRoundCanEarnTheBonus() {
        var win = new HallRoundResult(UUID.randomUUID(), BAGS, 0, 3, WIN);
        assertEquals(3, coordinator.completeRound(win));
        assertEquals(3, player.getNumber());
        assertEquals(0, coordinator.completeRound(round(BAGS, WIN)));
    }

    @Test
    void aNewSessionCanEarnTheBonusAgain() {
        assertEquals(3, coordinator.completeRound(round(BAGS, WIN)));

        Player newPlayer = new Player("Игрок", 0);
        GameCoordinator newSession = new GameCoordinator(strategy, newPlayer::addNumber);
        assertEquals(3, newSession.completeRound(round(BAGS, WIN)));
        assertEquals(3, newPlayer.getNumber());
    }

    private static HallRoundResult round(String machineId, HallRoundResult.Outcome outcome) {
        return new HallRoundResult(UUID.randomUUID(), machineId, 1, outcome == WIN ? 3 : 0, outcome);
    }
}
