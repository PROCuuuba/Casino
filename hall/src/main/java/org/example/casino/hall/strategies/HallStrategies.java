package org.example.casino.hall.strategies;

import org.example.casino.GameHistory;
import org.example.casino.HallStrategy;
import org.example.casino.RoundResult;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Правила начисления бонусов по методичке «Вегас (Игровой дом)», выпуск 3.
 * Все стратегии читают {@link RoundResult} и {@link GameHistory}; исход раунда
 * считается выигрышным, если приз превышает ставку (возврат ставки — проигрыш
 * с призом, равным ставке). Бонус начисляет координатор зала один раз за раунд.
 */
public final class HallStrategies {

    private HallStrategies() {
    }

    /** Каталог подключённых стратегий. Первая — стратегия без бонусов по умолчанию. */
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

    /** 0. Без бонусов — базовый режим зала, бонус всегда нулевой. */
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

    /** 1. Серия побед: каждые три выигрышных раунда подряд — бонус 3 монеты. Серия не прерывается при смене автомата. */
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

    /** 2. Утешительный бонус: каждые четыре проигрыша подряд — бонус 1 монета. Выигрыш сбрасывает счётчик. */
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

    /** 3. Первое знакомство: первый завершённый раунд на каждом новом автомате — бонус 1 монета (однократно за сеанс на автомат). */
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

    /** 4. Исследователь: раунды на трёх различных автоматах — бонус 4 монеты (однократно за сеанс, при достижении трёх). */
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

    /** 5. Постоянный посетитель: каждый пятый завершённый раунд — бонус 2 монеты (5-й, 10-й, 15-й и т.д.). */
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

    /** 6. Чередование: три раунда подряд на разных автоматах — бонус 2 монеты. Повтор автомата нарушает серию. */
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

    /** 7. Крупный выигрыш: основной приз раунда не меньше 10 монет — бонус 2 монеты. */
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

    /** 8. Возврат к игре: выигрыш сразу после двух проигрышей — бонус 2 монеты. */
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

    /** 9. Малые ставки: три раунда подряд со ставкой 1 монета — бонус 1 монета. Ставки разных автоматов учитываются вместе. */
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

    /** 10. Коллекционер побед: победы на трёх разных автоматах — бонус 5 монет (однократно за сеанс, при достижении трёх). */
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

    /** 11. Ровный счёт: если достаток игрока (монеты плюс все тикеты) после обычного начисления приза кратен 10 — бонус 1 монета. */
    public static final class EvenBalanceStrategy implements HallStrategy {
        private static final int DIVISOR = 10;
        private static final int BONUS = 1;

        @Override
        public String getName() {
            return "Ровный счёт";
        }

        @Override
        public int calculateBonus(RoundResult current, GameHistory history) {
            return org.example.casino.BalanceManager.getInstance().playerWealth() % DIVISOR == 0 ? BONUS : 0;
        }
    }

    /** 12. Первый успех: первая победа за сеанс — бонус 3 монеты (однократно). */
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
