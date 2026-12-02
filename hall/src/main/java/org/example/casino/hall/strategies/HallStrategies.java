package org.example.casino.hall.strategies;

import org.example.casino.BalanceManager;
import org.example.casino.GameHistory;
import org.example.casino.HallStrategy;
import org.example.casino.RoundResult;

import java.util.List;

public final class HallStrategies {

    private HallStrategies() {
    }

    public static List<HallStrategy> all() {
        return List.of(
                new NoBonusStrategy(),
                new EvenBalanceStrategy());
    }

    public static final class NoBonusStrategy implements HallStrategy {
        @Override
        public String getName() {
            return "Без бонусов";
        }

        @Override
        public int calculateBonus(RoundResult current, GameHistory history) {
            return 0;
        }
    }

    public static final class EvenBalanceStrategy implements HallStrategy {
        private static final int DIVISOR = 10;
        private static final int BONUS = 1;

        @Override
        public String getName() {
            return "Ровный счёт";
        }

        @Override
        public int calculateBonus(RoundResult current, GameHistory history) {
            return BalanceManager.getInstance().playerWealth() % DIVISOR == 0 ? BONUS : 0;
        }
    }
}
