package org.example.casino.hall;

import org.example.casino.BalanceManager;
import org.example.casino.RoundReporter;
import org.example.casino.RoundResult;
import org.example.casino.hall.strategies.HallStrategies;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BonusCoordinatorTest {

    private static RoundResult loss(long id, String machineId) {
        return new RoundResult(id, machineId, 1, 0, RoundResult.Outcome.LOSS);
    }

    @Test
    void creditsStrategyBonusToCommonBalance() {
        BonusCoordinator coordinator = new BonusCoordinator(new HallStrategies.RegularVisitorStrategy());
        try {
            int coinsBefore = BalanceManager.getInstance().getCoins();
            for (long id = 1; id <= 5; id++) {
                RoundReporter.report(loss(id, "barkalov.gamble"));
            }
            assertEquals(coinsBefore + 2, BalanceManager.getInstance().getCoins());
            assertEquals(5, coordinator.getHistory().size());
            assertEquals(2, coordinator.getLastBonus());
        } finally {
            coordinator.close();
        }
    }

    @Test
    void repeatedReportOfTheSameRoundDoesNotGrantBonusAgain() {
        BonusCoordinator coordinator = new BonusCoordinator(new HallStrategies.FirstSuccessStrategy());
        try {
            int coinsBefore = BalanceManager.getInstance().getCoins();
            RoundResult round = new RoundResult(RoundReporter.nextRoundId(), "barkalov.gamble", 1, 3, RoundResult.Outcome.WIN);
            RoundReporter.report(round);
            RoundReporter.report(round);
            assertEquals(1, coordinator.getHistory().size());
            assertEquals(coinsBefore + 3, BalanceManager.getInstance().getCoins());
        } finally {
            coordinator.close();
        }
    }

    @Test
    void switchingStrategyAppliesToNextRoundsOnly() {
        BonusCoordinator coordinator = new BonusCoordinator(new HallStrategies.NoBonusStrategy());
        try {
            int coinsBefore = BalanceManager.getInstance().getCoins();
            for (long id = 1; id <= 5; id++) {
                RoundReporter.report(loss(id, "barkalov.gamble"));
            }
            assertEquals(coinsBefore, BalanceManager.getInstance().getCoins());
            coordinator.setStrategy(new HallStrategies.RegularVisitorStrategy());
            for (long id = 6; id <= 10; id++) {
                RoundReporter.report(loss(id, "barkalov.gamble"));
            }
            assertEquals(coinsBefore + 2, BalanceManager.getInstance().getCoins());
        } finally {
            coordinator.close();
        }
    }

    @Test
    void historyAggregatesRoundsFromDifferentMachines() {
        BonusCoordinator coordinator = new BonusCoordinator(new HallStrategies.WinStreakStrategy());
        try {
            List<Integer> bonuses = new ArrayList<>();
            coordinator.addBonusListener((round, bonus) -> bonuses.add(bonus));
            RoundReporter.report(new RoundResult(RoundReporter.nextRoundId(), "barkalov.gamble", 1, 3, RoundResult.Outcome.WIN));
            RoundReporter.report(new RoundResult(RoundReporter.nextRoundId(), "putilin.pouches", 1, 3, RoundResult.Outcome.WIN));
            RoundReporter.report(new RoundResult(RoundReporter.nextRoundId(), "varganov.bags", 1, 3, RoundResult.Outcome.WIN));
            assertEquals(3, coordinator.getHistory().size());
            assertEquals(List.of(3), bonuses);
        } finally {
            coordinator.close();
        }
    }

    @Test
    void strategySeesRoundsFromDifferentMachinesAsOneSession() {
        BonusCoordinator coordinator = new BonusCoordinator(new HallStrategies.ExplorerStrategy());
        try {
            List<Integer> bonuses = new ArrayList<>();
            coordinator.addBonusListener((round, bonus) -> bonuses.add(bonus));
            RoundReporter.report(loss(RoundReporter.nextRoundId(), "barkalov.gamble"));
            RoundReporter.report(loss(RoundReporter.nextRoundId(), "larin.threerows"));
            RoundReporter.report(loss(RoundReporter.nextRoundId(), "putilin.pouches"));
            assertEquals(3, coordinator.getHistory().size());
            assertEquals(List.of(4), bonuses);
        } finally {
            coordinator.close();
        }
    }

    @Test
    void roundObserversReceiveLossesAndWinsWithoutDuplicateReports() {
        BonusCoordinator coordinator = new BonusCoordinator(new HallStrategies.NoBonusStrategy());
        try {
            List<RoundResult> rounds = new ArrayList<>();
            java.util.function.BiConsumer<RoundResult, Integer> listener = (round, bonus) -> {
                rounds.add(round);
                assertEquals(0, bonus);
            };
            coordinator.addRoundListener(listener);
            RoundResult loss = loss(RoundReporter.nextRoundId(), "a");
            RoundReporter.report(loss);
            RoundReporter.report(loss);
            RoundReporter.report(new RoundResult(RoundReporter.nextRoundId(), "b", 1, 2, RoundResult.Outcome.WIN));
            assertEquals(2, rounds.size());
            assertEquals(2, coordinator.getHistory().size());
            coordinator.removeRoundListener(listener);
            RoundReporter.report(loss(RoundReporter.nextRoundId(), "c"));
            assertEquals(2, rounds.size());
        } finally {
            coordinator.close();
        }
    }

    @Test
    void roundObserverReceivesTheCreditedBonusAndStopsAfterClose() {
        BonusCoordinator coordinator = new BonusCoordinator(new HallStrategies.FirstSuccessStrategy());
        try {
            int before = BalanceManager.getInstance().getCoins();
            List<Integer> bonuses = new ArrayList<>();
            coordinator.addRoundListener((round, bonus) -> {
                bonuses.add(bonus);
                assertEquals(before + bonus, BalanceManager.getInstance().getCoins());
            });
            RoundReporter.report(new RoundResult(RoundReporter.nextRoundId(), "a", 1, 2, RoundResult.Outcome.WIN));
            assertEquals(List.of(3), bonuses);
            coordinator.close();
            RoundReporter.report(loss(RoundReporter.nextRoundId(), "b"));
            assertEquals(List.of(3), bonuses);
        } finally {
            coordinator.close();
        }
    }

}
