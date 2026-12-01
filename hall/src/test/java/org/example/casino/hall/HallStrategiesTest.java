package org.example.casino.hall;

import org.example.casino.BalanceManager;
import org.example.casino.HallStrategy;
import org.example.casino.InMemoryGameHistory;
import org.example.casino.RoundResult;
import org.example.casino.hall.strategies.HallStrategies;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Проверка соответствия T3.1–T3.3: каждая стратегия возвращает ожидаемый бонус,
 * не начисляет бонус без основания и срабатывает ровно на границе условия.
 */
class HallStrategiesTest {

    private static RoundResult round(long id, String machineId, int bet, int prize) {
        return new RoundResult(id, machineId, bet, prize,
                prize > bet ? RoundResult.Outcome.WIN : RoundResult.Outcome.LOSS);
    }

    private static RoundResult loss(long id, String machineId) {
        return round(id, machineId, 1, 0);
    }

    private static RoundResult win(long id, String machineId) {
        return round(id, machineId, 1, 3);
    }

    /** Стратегия с предзаполненной историей; возвращает бонус за последний раунд. */
    private static int bonusOf(HallStrategy strategy, RoundResult... rounds) {
        InMemoryGameHistory history = new InMemoryGameHistory();
        for (RoundResult round : rounds) {
            history.add(round);
        }
        return strategy.calculateBonus(rounds[rounds.length - 1], history);
    }

    @Test
    void catalogContainsAllTwelveVariantsPlusNoBonus() {
        List<HallStrategy> strategies = HallStrategies.all();
        assertEquals(13, strategies.size());
        Set<String> names = new HashSet<>();
        for (HallStrategy strategy : strategies) {
            assertTrue(names.add(strategy.getName()), "Повтор имени стратегии: " + strategy.getName());
        }
        assertEquals("Без бонусов", strategies.getFirst().getName());
    }

    @Test
    void winStreakPaysEveryThreeConsecutiveWinsAndSurvivesMachineSwitch() {
        HallStrategy strategy = new HallStrategies.WinStreakStrategy();
        assertEquals(0, bonusOf(strategy, win(1, "a"), win(2, "b")));
        assertEquals(3, bonusOf(strategy, win(1, "a"), win(2, "b"), win(3, "c")));
        assertEquals(3, bonusOf(strategy,
                win(1, "a"), win(2, "a"), win(3, "a"), win(4, "b"), win(5, "b"), win(6, "b")));
        assertEquals(0, bonusOf(strategy, loss(1, "a"), win(2, "b"), win(3, "b")));
        assertEquals(0, bonusOf(strategy, win(1, "a"), win(2, "a"), win(3, "a"), loss(4, "b"), win(5, "b"), win(6, "b")));
    }

    @Test
    void consolationPaysAfterFourConsecutiveLossesAndWinResetsCounter() {
        HallStrategy strategy = new HallStrategies.ConsolationStrategy();
        assertEquals(0, bonusOf(strategy, loss(1, "a"), loss(2, "a"), loss(3, "a")));
        assertEquals(1, bonusOf(strategy, loss(1, "a"), loss(2, "b"), loss(3, "c"), loss(4, "d")));
        assertEquals(0, bonusOf(strategy, loss(1, "a"), loss(2, "a"), loss(3, "a"), win(4, "a"), loss(5, "a")));
    }

    @Test
    void firstEncounterPaysOncePerMachine() {
        HallStrategy strategy = new HallStrategies.FirstEncounterStrategy();
        assertEquals(1, bonusOf(strategy, loss(1, "a")));
        assertEquals(0, bonusOf(strategy, loss(1, "a"), win(2, "a")));
        assertEquals(1, bonusOf(strategy, loss(1, "a"), win(2, "a"), loss(3, "b")));
    }

    @Test
    void explorerPaysOnceWhenThirdDistinctMachineAppears() {
        HallStrategy strategy = new HallStrategies.ExplorerStrategy();
        assertEquals(0, bonusOf(strategy, loss(1, "a"), loss(2, "b")));
        assertEquals(4, bonusOf(strategy, loss(1, "a"), loss(2, "b"), loss(3, "c")));
        assertEquals(0, bonusOf(strategy, loss(1, "a"), loss(2, "b"), loss(3, "c"), loss(4, "d")));
        assertEquals(4, bonusOf(strategy, loss(1, "a"), loss(2, "a"), loss(3, "b"), loss(4, "b"), loss(5, "c")));
    }

    @Test
    void regularVisitorPaysOnEveryFifthRound() {
        HallStrategy strategy = new HallStrategies.RegularVisitorStrategy();
        assertEquals(0, bonusOf(strategy, loss(1, "a"), loss(2, "a"), loss(3, "a"), loss(4, "a")));
        assertEquals(2, bonusOf(strategy, loss(1, "a"), loss(2, "a"), loss(3, "a"), loss(4, "a"), loss(5, "a")));
        RoundResult[] ten = new RoundResult[10];
        for (int i = 0; i < ten.length; i++) {
            ten[i] = loss(i + 1, "a");
        }
        assertEquals(2, bonusOf(strategy, ten));
    }

    @Test
    void alternationPaysForThreeRoundsOnDifferentMachines() {
        HallStrategy strategy = new HallStrategies.AlternationStrategy();
        assertEquals(0, bonusOf(strategy, loss(1, "a"), loss(2, "b")));
        assertEquals(2, bonusOf(strategy, loss(1, "a"), loss(2, "b"), loss(3, "c")));
        assertEquals(0, bonusOf(strategy, loss(1, "a"), loss(2, "b"), loss(3, "c"), loss(4, "c")));
        assertEquals(0, bonusOf(strategy, loss(1, "a"), loss(2, "a"), loss(3, "a")));
    }

    @Test
    void bigWinPaysWhenPrizeReachesThreshold() {
        HallStrategy strategy = new HallStrategies.BigWinStrategy();
        assertEquals(2, bonusOf(strategy, round(1, "a", 5, 10)));
        assertEquals(0, bonusOf(strategy, round(1, "a", 5, 9)));
        assertEquals(2, bonusOf(strategy, round(1, "a", 10, 12)));
    }

    @Test
    void comebackPaysForWinRightAfterTwoLosses() {
        HallStrategy strategy = new HallStrategies.ComebackStrategy();
        assertEquals(2, bonusOf(strategy, loss(1, "a"), loss(2, "b"), win(3, "c")));
        assertEquals(0, bonusOf(strategy, loss(1, "a"), win(2, "b")));
        assertEquals(0, bonusOf(strategy, loss(1, "a"), loss(2, "a"), loss(3, "a")));
        assertEquals(0, bonusOf(strategy, loss(1, "a"), loss(2, "a"), win(3, "a"), win(4, "b")));
        assertEquals(2, bonusOf(strategy,
                loss(1, "a"), loss(2, "a"), win(3, "a"), loss(4, "a"), loss(5, "a"), win(6, "b")));
    }

    @Test
    void smallBetsPaysAfterThreeRoundsWithBetOne() {
        HallStrategy strategy = new HallStrategies.SmallBetsStrategy();
        assertEquals(0, bonusOf(strategy, loss(1, "a"), loss(2, "b")));
        assertEquals(1, bonusOf(strategy, loss(1, "a"), loss(2, "b"), loss(3, "c")));
        assertEquals(0, bonusOf(strategy, loss(1, "a"), round(2, "b", 2, 0), loss(3, "c")));
        assertEquals(1, bonusOf(strategy, win(1, "a"), loss(2, "b"), loss(3, "c")));
    }

    @Test
    void winCollectorPaysOnceForWinsOnThreeDifferentMachines() {
        HallStrategy strategy = new HallStrategies.WinCollectorStrategy();
        assertEquals(0, bonusOf(strategy, win(1, "a"), win(2, "b")));
        assertEquals(5, bonusOf(strategy, win(1, "a"), win(2, "b"), win(3, "c")));
        assertEquals(0, bonusOf(strategy, win(1, "a"), win(2, "b"), win(3, "c"), win(4, "d")));
        assertEquals(0, bonusOf(strategy, win(1, "a"), win(2, "a"), win(3, "a")));
    }

    @Test
    void evenBalancePaysWhenPlayerWealthIsDivisibleByTen() {
        BalanceManager balance = BalanceManager.getInstance();
        int needed = (10 - balance.playerWealth() % 10) % 10;
        if (needed > 0) {
            balance.addCoins(needed);
        }
        HallStrategy strategy = new HallStrategies.EvenBalanceStrategy();
        assertEquals(1, bonusOf(strategy, loss(1, "a")));
        balance.addCoins(1);
        assertEquals(0, bonusOf(strategy, loss(1, "a"), loss(2, "a")));
    }

    @Test
    void firstSuccessPaysOnlyForTheFirstWinOfTheSession() {
        HallStrategy strategy = new HallStrategies.FirstSuccessStrategy();
        assertEquals(0, bonusOf(strategy, loss(1, "a")));
        assertEquals(3, bonusOf(strategy, loss(1, "a"), win(2, "b")));
        assertEquals(0, bonusOf(strategy, loss(1, "a"), win(2, "b"), win(3, "c")));
    }

    @Test
    void noBonusStrategyNeverPays() {
        HallStrategy strategy = new HallStrategies.NoBonusStrategy();
        assertEquals(0, bonusOf(strategy, win(1, "a"), win(2, "b"), win(3, "c"), win(4, "d"), win(5, "e")));
    }

    @Test
    void strategySeesCurrentRoundInsideHistory() {
        HallStrategy strategy = new HallStrategies.RegularVisitorStrategy();
        InMemoryGameHistory history = new InMemoryGameHistory();
        for (int i = 1; i <= 4; i++) {
            history.add(loss(i, "a"));
        }
        RoundResult fifth = loss(5, "a");
        history.add(fifth);
        assertEquals(5, history.size());
        assertEquals(2, strategy.calculateBonus(fifth, history));
    }
}
