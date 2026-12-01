package org.example.casino.hall;

import org.example.casino.BalanceManager;
import org.example.casino.RoundReporter;
import org.example.casino.RoundResult;
import org.example.casino.hall.strategies.HallStrategies;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Проверка соответствия T3.4–T3.6: общая история раундов, единственный бонус
 * за раунд, смена стратегии без пересчёта прошлых бонусов. Сообщение реального
 * игрового модуля проверяет {@code RouletteRoundReportingTest} в модуле путилина.
 */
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
            RoundReporter.report(round); // повторное сообщение о том же раунде
            assertEquals(1, coordinator.getHistory().size(), "повтор раунда не должен дублироваться в истории");
            assertEquals(coinsBefore + 3, BalanceManager.getInstance().getCoins(), "повторный бонус за тот же раунд не начисляется");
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
            assertEquals(coinsBefore, BalanceManager.getInstance().getCoins(), "без бонусов начислений нет");
            coordinator.setStrategy(new HallStrategies.RegularVisitorStrategy());
            for (long id = 6; id <= 10; id++) {
                RoundReporter.report(loss(id, "barkalov.gamble"));
            }
            assertEquals(coinsBefore + 2, BalanceManager.getInstance().getCoins(),
                    "новая стратегия работает со следующих раундов, прошлые не пересчитываются");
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
            assertEquals(List.of(3), bonuses, "серия побед складывается из раундов разных автоматов");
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
            assertEquals(List.of(4), bonuses, "стратегия «Исследователь» учитывает раунды разных автоматов одного сеанса");
        } finally {
            coordinator.close();
        }
    }
}
