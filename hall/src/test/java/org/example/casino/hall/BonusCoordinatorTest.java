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

    private static void makeWealthDivisibleByTen() {
        BalanceManager balance = BalanceManager.getInstance();
        int needed = (10 - balance.playerWealth() % 10) % 10;
        if (needed > 0) {
            balance.addCoins(needed);
        }
    }

    @Test
    void creditsVariantElevenBonusToCommonBalance() {
        BonusCoordinator coordinator = new BonusCoordinator(new HallStrategies.EvenBalanceStrategy());
        try {
            makeWealthDivisibleByTen();
            int coinsBefore = BalanceManager.getInstance().getCoins();
            RoundReporter.report(loss(RoundReporter.nextRoundId(), "barkalov.lotto536"));
            assertEquals(coinsBefore + 1, BalanceManager.getInstance().getCoins());
            assertEquals(1, coordinator.getHistory().size());
            assertEquals(1, coordinator.getLastBonus());
        } finally {
            coordinator.close();
        }
    }

    @Test
    void grantsNoBonusWhenWealthIsNotDivisibleByTen() {
        BonusCoordinator coordinator = new BonusCoordinator(new HallStrategies.EvenBalanceStrategy());
        try {
            makeWealthDivisibleByTen();
            BalanceManager.getInstance().addCoins(1);
            int coinsBefore = BalanceManager.getInstance().getCoins();
            RoundReporter.report(loss(RoundReporter.nextRoundId(), "barkalov.lotto536"));
            assertEquals(coinsBefore, BalanceManager.getInstance().getCoins());
            assertEquals(0, coordinator.getLastBonus());
        } finally {
            coordinator.close();
        }
    }

    @Test
    void repeatedReportOfTheSameRoundDoesNotGrantBonusAgain() {
        BonusCoordinator coordinator = new BonusCoordinator(new HallStrategies.EvenBalanceStrategy());
        try {
            makeWealthDivisibleByTen();
            int coinsBefore = BalanceManager.getInstance().getCoins();
            RoundResult round = loss(RoundReporter.nextRoundId(), "barkalov.lotto536");
            RoundReporter.report(round);
            RoundReporter.report(round);
            assertEquals(1, coordinator.getHistory().size());
            assertEquals(coinsBefore + 1, BalanceManager.getInstance().getCoins());
        } finally {
            coordinator.close();
        }
    }

    @Test
    void switchingStrategyAppliesToNextRoundsOnly() {
        BonusCoordinator coordinator = new BonusCoordinator(new HallStrategies.NoBonusStrategy());
        try {
            makeWealthDivisibleByTen();
            int coinsBefore = BalanceManager.getInstance().getCoins();
            for (long id = 1; id <= 3; id++) {
                RoundReporter.report(loss(id, "barkalov.lotto536"));
            }
            assertEquals(coinsBefore, BalanceManager.getInstance().getCoins());
            coordinator.setStrategy(new HallStrategies.EvenBalanceStrategy());
            RoundReporter.report(loss(4, "barkalov.lotto536"));
            assertEquals(coinsBefore + 1, BalanceManager.getInstance().getCoins());
        } finally {
            coordinator.close();
        }
    }

    @Test
    void historyAggregatesRoundsFromDifferentMachines() {
        BonusCoordinator coordinator = new BonusCoordinator(new HallStrategies.EvenBalanceStrategy());
        try {
            List<Integer> bonuses = new ArrayList<>();
            coordinator.addBonusListener((round, bonus) -> bonuses.add(bonus));
            RoundReporter.report(loss(RoundReporter.nextRoundId(), "barkalov.lotto536"));
            RoundReporter.report(loss(RoundReporter.nextRoundId(), "putilin.pouches"));
            makeWealthDivisibleByTen();
            RoundReporter.report(loss(RoundReporter.nextRoundId(), "varganov.bags"));
            assertEquals(3, coordinator.getHistory().size());
            assertEquals(List.of(1), bonuses);
        } finally {
            coordinator.close();
        }
    }
}
