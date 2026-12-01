package org.example.gamble.strategy;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.IntConsumer;

public final class GameCoordinator {
    private final Map<UUID, HallRoundResult> completedRounds = new LinkedHashMap<>();
    private final IntConsumer creditBonus;
    private final HallStrategy strategy;

    public GameCoordinator(HallStrategy strategy, IntConsumer creditBonus) {
        this.strategy = Objects.requireNonNull(strategy);
        this.creditBonus = Objects.requireNonNull(creditBonus);
    }

    public synchronized List<HallRoundResult> history() {
        return List.copyOf(completedRounds.values());
    }

    public synchronized int completeRound(HallRoundResult result) {
        if (completedRounds.containsKey(result.roundId())) {
            return 0;
        }

        int bonus = strategy.calculateBonus(result, history());
        if (bonus < 0) {
            throw new IllegalStateException("Бонус стратегии не может быть отрицательным");
        }
        completedRounds.put(result.roundId(), result);
        if (bonus > 0) {
            creditBonus.accept(bonus);
        }
        return bonus;
    }
}
