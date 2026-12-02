package strategy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Модульные и интеграционные проверки стратегии Вариант 1 («Серия побед») и BonusCoordinator
class WinStreakStrategyTest {

    // T3.1: три выигрышных раунда подряд начисляют бонус 3 монеты
    @Test
    void threeWinsInRowAwardsThreeCoins() {
        BonusCoordinator coordinator = new BonusCoordinator(new WinStreakStrategy());

        assertEquals(0, coordinator.processRound(new RoundResult(1, "korentsov", 1, 2, RoundResult.Outcome.WIN)));
        assertEquals(0, coordinator.processRound(new RoundResult(2, "korentsov", 1, 2, RoundResult.Outcome.WIN)));
        assertEquals(3, coordinator.processRound(new RoundResult(3, "korentsov", 1, 2, RoundResult.Outcome.WIN)));
    }

    // T3.2: при 1-2 победах или при проигрыше бонус равен нулю
    @Test
    void noBonusWithoutThreeConsecutiveWins() {
        BonusCoordinator coordinator = new BonusCoordinator(new WinStreakStrategy());

        assertEquals(0, coordinator.processRound(new RoundResult(1, "korentsov", 1, 2, RoundResult.Outcome.WIN)));
        assertEquals(0, coordinator.processRound(new RoundResult(2, "korentsov", 1, 2, RoundResult.Outcome.WIN)));
        assertEquals(0, coordinator.processRound(new RoundResult(3, "korentsov", 1, 0, RoundResult.Outcome.LOSS)));
        assertEquals(0, coordinator.processRound(new RoundResult(4, "korentsov", 1, 2, RoundResult.Outcome.WIN)));
    }

    // T3.3: границы серии (1..6 побед дают 0, 0, 3, 0, 0, 3) и сброс проигрышем
    @Test
    void streakBoundariesAndResetOnLoss() {
        BonusCoordinator coordinator = new BonusCoordinator(new WinStreakStrategy());

        int[] expected = {0, 0, 3, 0, 0, 3};
        for (int i = 0; i < expected.length; i++) {
            int bonus = coordinator.processRound(
                    new RoundResult(i + 1L, "korentsov", 1, 2, RoundResult.Outcome.WIN)
            );
            assertEquals(expected[i], bonus, "Шаг серии " + (i + 1));
        }

        // Проигрыш сбрасывает накопленную серию
        assertEquals(0, coordinator.processRound(new RoundResult(7, "korentsov", 1, 0, RoundResult.Outcome.LOSS)));
        assertEquals(0, coordinator.getCurrentWinStreak());
        assertEquals(0, coordinator.processRound(new RoundResult(8, "korentsov", 1, 2, RoundResult.Outcome.WIN)));
        assertEquals(0, coordinator.processRound(new RoundResult(9, "korentsov", 1, 2, RoundResult.Outcome.WIN)));
        assertEquals(3, coordinator.processRound(new RoundResult(10, "korentsov", 1, 2, RoundResult.Outcome.WIN)));
    }

    // T3.4: серия побед сохраняется при смене автомата в общей истории зала
    @Test
    void streakPersistsAcrossDifferentMachines() {
        BonusCoordinator coordinator = new BonusCoordinator(new WinStreakStrategy());

        assertEquals(0, coordinator.processRound(new RoundResult(1, "korentsov", 1, 2, RoundResult.Outcome.WIN)));
        assertEquals(0, coordinator.processRound(new RoundResult(2, "larin", 1, 3, RoundResult.Outcome.WIN)));
        assertEquals(3, coordinator.processRound(new RoundResult(3, "putilin", 2, 4, RoundResult.Outcome.WIN)));
        assertEquals(3, coordinator.getHistory().size());
    }

    // T3.5: повторная передача раунда с тем же roundId игнорируется и не начисляет бонус дважды
    @Test
    void duplicateRoundIdIsIgnored() {
        BonusCoordinator coordinator = new BonusCoordinator(new WinStreakStrategy());

        coordinator.processRound(new RoundResult(1, "korentsov", 1, 2, RoundResult.Outcome.WIN));
        coordinator.processRound(new RoundResult(2, "korentsov", 1, 2, RoundResult.Outcome.WIN));

        RoundResult thirdWin = new RoundResult(3, "korentsov", 1, 2, RoundResult.Outcome.WIN);
        assertEquals(3, coordinator.processRound(thirdWin));
        assertEquals(0, coordinator.processRound(thirdWin));
        assertEquals(3, coordinator.getHistory().size());
    }

    // T3.6: смена стратегии применяется к новым раундам и не пересчитывает прошлые
    @Test
    void switchingStrategyAppliesOnlyToSubsequentRounds() {
        BonusCoordinator coordinator = new BonusCoordinator(new WinStreakStrategy());

        assertEquals(0, coordinator.processRound(new RoundResult(1, "korentsov", 1, 2, RoundResult.Outcome.WIN)));
        assertEquals(0, coordinator.processRound(new RoundResult(2, "korentsov", 1, 2, RoundResult.Outcome.WIN)));

        // Переключаемся на пользовательскую стратегию (+5 за любой раунд)
        coordinator.setStrategy(new HallStrategy() {
            @Override
            public String getName() {
                return "Тестовая стратегия";
            }

            @Override
            public int calculateBonus(RoundResult current, GameHistory history) {
                return 5;
            }
        });

        assertEquals(5, coordinator.processRound(new RoundResult(3, "korentsov", 1, 2, RoundResult.Outcome.WIN)));

        // Отключаем стратегию (режим «Без бонусов»)
        coordinator.setStrategy(null);
        assertEquals(0, coordinator.processRound(new RoundResult(4, "korentsov", 1, 2, RoundResult.Outcome.WIN)));
        assertEquals(4, coordinator.getHistory().size());
    }
}
