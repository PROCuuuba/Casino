package org.example.casino.hall.strategies;

import org.example.casino.BalanceManager;
import org.example.casino.GameHistory;
import org.example.casino.HallStrategy;
import org.example.casino.RoundResult;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class HallStrategies {

    private HallStrategies() {
    }

    public static List<HallStrategy> all() {
        return List.of(
                new NoBonusStrategy(),
                new WinStreakStrategy(),
                new ConsolationStrategy(),
                new FirstEncounterStrategy(),
                new ExplorerStrategy(),
                new RegularVisitorStrategy(),
                new AlternationStrategy(),
                new BigWinStrategy(),
                new ComebackStrategy(),
                new SmallBetsStrategy(),
                new WinCollectorStrategy(),
                new EvenBalanceStrategy(),
                new FirstSuccessStrategy());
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

    public static final class WinStreakStrategy implements HallStrategy {
        private static final int STREAK_LENGTH = 3;
        private static final int BONUS = 3;

        @Override
        public String getName() {
            return "Серия побед";
        }

        @Override
        public int calculateBonus(RoundResult current, GameHistory history) {
            int streak = 0;
            List<RoundResult> rounds = history.rounds();
            for (int i = rounds.size() - 1; i >= 0; i--) {
                if (rounds.get(i).outcome() != RoundResult.Outcome.WIN) {
                    break;
                }
                streak++;
            }
            return streak > 0 && streak % STREAK_LENGTH == 0 ? BONUS : 0;
        }
    }

    public static final class ConsolationStrategy implements HallStrategy {
        private static final int STREAK_LENGTH = 4;
        private static final int BONUS = 1;

        @Override
        public String getName() {
            return "Утешительный бонус";
        }

        @Override
        public int calculateBonus(RoundResult current, GameHistory history) {
            int streak = 0;
            List<RoundResult> rounds = history.rounds();
            for (int i = rounds.size() - 1; i >= 0; i--) {
                if (rounds.get(i).outcome() != RoundResult.Outcome.LOSS) {
                    break;
                }
                streak++;
            }
            return streak > 0 && streak % STREAK_LENGTH == 0 ? BONUS : 0;
        }
    }

    public static final class FirstEncounterStrategy implements HallStrategy {
        private static final int BONUS = 1;

        @Override
        public String getName() {
            return "Первое знакомство";
        }

        @Override
        public int calculateBonus(RoundResult current, GameHistory history) {
            for (RoundResult round : history.rounds()) {
                if (round.roundId() != current.roundId() && round.machineId().equals(current.machineId())) {
                    return 0;
                }
            }
            return BONUS;
        }
    }

    public static final class ExplorerStrategy implements HallStrategy {
        private static final int MACHINES_NEEDED = 3;
        private static final int BONUS = 4;

        @Override
        public String getName() {
            return "Исследователь";
        }

        @Override
        public int calculateBonus(RoundResult current, GameHistory history) {
            Set<String> machines = new HashSet<>();
            for (RoundResult round : history.rounds()) {
                machines.add(round.machineId());
            }
            return machines.size() == MACHINES_NEEDED ? BONUS : 0;
        }
    }

    public static final class RegularVisitorStrategy implements HallStrategy {
        private static final int EVERY_ROUNDS = 5;
        private static final int BONUS = 2;

        @Override
        public String getName() {
            return "Постоянный посетитель";
        }

        @Override
        public int calculateBonus(RoundResult current, GameHistory history) {
            return history.size() % EVERY_ROUNDS == 0 ? BONUS : 0;
        }
    }

    public static final class AlternationStrategy implements HallStrategy {
        private static final int WINDOW = 3;
        private static final int BONUS = 2;

        @Override
        public String getName() {
            return "Чередование";
        }

        @Override
        public int calculateBonus(RoundResult current, GameHistory history) {
            List<RoundResult> rounds = history.rounds();
            if (rounds.size() < WINDOW) {
                return 0;
            }
            Set<String> machines = new HashSet<>();
            for (int i = rounds.size() - WINDOW; i < rounds.size(); i++) {
                machines.add(rounds.get(i).machineId());
            }
            return machines.size() == WINDOW ? BONUS : 0;
        }
    }

    public static final class BigWinStrategy implements HallStrategy {
        private static final int PRIZE_THRESHOLD = 10;
        private static final int BONUS = 2;

        @Override
        public String getName() {
            return "Крупный выигрыш";
        }

        @Override
        public int calculateBonus(RoundResult current, GameHistory history) {
            return current.prize() >= PRIZE_THRESHOLD ? BONUS : 0;
        }
    }

    public static final class ComebackStrategy implements HallStrategy {
        private static final int BONUS = 2;

        @Override
        public String getName() {
            return "Возврат к игре";
        }

        @Override
        public int calculateBonus(RoundResult current, GameHistory history) {
            List<RoundResult> rounds = history.rounds();
            if (rounds.size() < 3 || current.outcome() != RoundResult.Outcome.WIN) {
                return 0;
            }
            int n = rounds.size();
            return rounds.get(n - 3).outcome() == RoundResult.Outcome.LOSS
                    && rounds.get(n - 2).outcome() == RoundResult.Outcome.LOSS ? BONUS : 0;
        }
    }

    public static final class SmallBetsStrategy implements HallStrategy {
        private static final int SMALL_BET = 1;
        private static final int WINDOW = 3;
        private static final int BONUS = 1;

        @Override
        public String getName() {
            return "Малые ставки";
        }

        @Override
        public int calculateBonus(RoundResult current, GameHistory history) {
            List<RoundResult> rounds = history.rounds();
            if (rounds.size() < WINDOW) {
                return 0;
            }
            for (int i = rounds.size() - WINDOW; i < rounds.size(); i++) {
                if (rounds.get(i).bet() != SMALL_BET) {
                    return 0;
                }
            }
            return BONUS;
        }
    }

    public static final class WinCollectorStrategy implements HallStrategy {
        private static final int MACHINES_NEEDED = 3;
        private static final int BONUS = 5;

        @Override
        public String getName() {
            return "Коллекционер побед";
        }

        @Override
        public int calculateBonus(RoundResult current, GameHistory history) {
            Set<String> machines = new HashSet<>();
            for (RoundResult round : history.rounds()) {
                if (round.outcome() == RoundResult.Outcome.WIN) {
                    machines.add(round.machineId());
                }
            }
            return machines.size() == MACHINES_NEEDED ? BONUS : 0;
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

    public static final class FirstSuccessStrategy implements HallStrategy {
        private static final int BONUS = 3;

        @Override
        public String getName() {
            return "Первый успех";
        }

        @Override
        public int calculateBonus(RoundResult current, GameHistory history) {
            if (current.outcome() != RoundResult.Outcome.WIN) {
                return 0;
            }
            for (RoundResult round : history.rounds()) {
                if (round.roundId() != current.roundId() && round.outcome() == RoundResult.Outcome.WIN) {
                    return 0;
                }
            }
            return BONUS;
        }
    }
}
