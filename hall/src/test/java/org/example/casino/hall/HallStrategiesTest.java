package org.example.casino.hall;

import org.example.casino.BalanceManager;
import org.example.casino.HallStrategy;
import org.example.casino.InMemoryGameHistory;
import org.example.casino.RoundResult;
import org.example.casino.hall.strategies.HallStrategies;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HallStrategiesTest {

    private static RoundResult round(long id, String machineId, int bet, int prize) {
        return new RoundResult(id, machineId, bet, prize,
                prize > bet ? RoundResult.Outcome.WIN : RoundResult.Outcome.LOSS);
    }

    private static RoundResult loss(long id, String machineId) {
        return round(id, machineId, 1, 0);
    }

    private static int bonusOf(HallStrategy strategy, RoundResult... rounds) {
        InMemoryGameHistory history = new InMemoryGameHistory();
        for (RoundResult round : rounds) {
            history.add(round);
        }
        return strategy.calculateBonus(rounds[rounds.length - 1], history);
    }

    private static void makeWealthDivisibleByTen() {
        BalanceManager balance = BalanceManager.getInstance();
        int needed = (10 - balance.playerWealth() % 10) % 10;
        if (needed > 0) {
            balance.addCoins(needed);
        }
    }

    @Test
    void catalogContainsVariantElevenPlusNoBonus() {
        List<HallStrategy> strategies = HallStrategies.all();
        assertEquals(2, strategies.size());
        assertEquals("Без бонусов", strategies.get(0).getName());
        assertEquals("Ровный счёт", strategies.get(1).getName());
    }

    @Test
    void evenBalancePaysWhenPlayerWealthIsDivisibleByTen() {
        makeWealthDivisibleByTen();
        HallStrategy strategy = new HallStrategies.EvenBalanceStrategy();
        assertEquals(1, bonusOf(strategy, loss(1, "barkalov.lotto536")));
    }

    @Test
    void evenBalancePaysZeroWhenPlayerWealthIsNotDivisibleByTen() {
        BalanceManager balance = BalanceManager.getInstance();
        makeWealthDivisibleByTen();
        balance.addCoins(1);
        HallStrategy strategy = new HallStrategies.EvenBalanceStrategy();
        assertEquals(0, bonusOf(strategy, loss(1, "barkalov.lotto536")));
    }

    @Test
    void evenBalanceDoesNotDependOnRoundOutcomeOrMachine() {
        BalanceManager balance = BalanceManager.getInstance();
        HallStrategy strategy = new HallStrategies.EvenBalanceStrategy();
        makeWealthDivisibleByTen();
        assertEquals(1, bonusOf(strategy, round(1, "barkalov.lotto536", 2, 0)));
        makeWealthDivisibleByTen();
        assertEquals(1, bonusOf(strategy, round(1, "any.machine", 1, 3)));
    }

    @Test
    void noBonusStrategyNeverPays() {
        HallStrategy strategy = new HallStrategies.NoBonusStrategy();
        makeWealthDivisibleByTen();
        assertEquals(0, bonusOf(strategy, round(1, "barkalov.lotto536", 2, 10)));
    }

    @Test
    void strategySeesCurrentRoundInsideHistory() {
        BalanceManager balance = BalanceManager.getInstance();
        HallStrategy strategy = new HallStrategies.EvenBalanceStrategy();
        InMemoryGameHistory history = new InMemoryGameHistory();
        for (int i = 1; i <= 4; i++) {
            history.add(loss(i, "barkalov.lotto536"));
        }
        makeWealthDivisibleByTen();
        RoundResult fifth = loss(5, "barkalov.lotto536");
        history.add(fifth);
        assertEquals(5, history.size());
        assertEquals(1, strategy.calculateBonus(fifth, history));
        balance.addCoins(1);
        assertEquals(0, strategy.calculateBonus(fifth, history));
    }
}
