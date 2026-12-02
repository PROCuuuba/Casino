package org.example.casino.hall;

import org.example.casino.BalanceManager;
import org.example.casino.GameHistory;
import org.example.casino.HallStrategy;
import org.example.casino.InMemoryGameHistory;
import org.example.casino.RoundReporter;
import org.example.casino.RoundResult;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class BonusCoordinator {

    private final InMemoryGameHistory history = new InMemoryGameHistory();
    private final Set<Long> processedRoundIds = new HashSet<>();
    private final List<BiConsumer<RoundResult, Integer>> bonusListeners = new CopyOnWriteArrayList<>();
    private final List<BiConsumer<RoundResult, Integer>> roundListeners = new CopyOnWriteArrayList<>();
    private final BalanceManager balanceManager = BalanceManager.getInstance();
    private final Consumer<RoundResult> roundListener = this::onRound;
    private HallStrategy strategy;
    private RoundResult lastRound;
    private int lastBonus;

    public BonusCoordinator(HallStrategy initialStrategy) {
        strategy = Objects.requireNonNull(initialStrategy, "initialStrategy");
        RoundReporter.addListener(roundListener);
    }

    public void close() {
        RoundReporter.removeListener(roundListener);
        roundListeners.clear();
        bonusListeners.clear();
    }

    public synchronized void setStrategy(HallStrategy newStrategy) {
        strategy = Objects.requireNonNull(newStrategy, "newStrategy");
    }

    public synchronized HallStrategy getStrategy() {
        return strategy;
    }

    public GameHistory getHistory() {
        return history;
    }

    public synchronized RoundResult getLastRound() {
        return lastRound;
    }

    public synchronized int getLastBonus() {
        return lastBonus;
    }

    public void addBonusListener(BiConsumer<RoundResult, Integer> listener) {
        bonusListeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public void addRoundListener(BiConsumer<RoundResult, Integer> listener) {
        roundListeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public void removeRoundListener(BiConsumer<RoundResult, Integer> listener) {
        roundListeners.remove(listener);
    }

    private void onRound(RoundResult round) {
        int bonus;
        synchronized (this) {
            if (!processedRoundIds.add(round.roundId())) {
                return;
            }
            history.add(round);
            bonus = strategy.calculateBonus(round, history);
            if (bonus < 0) {
                throw new IllegalStateException("Стратегия «" + strategy.getName() + "» вернула отрицательный бонус");
            }
            lastRound = round;
            lastBonus = bonus;
        }
        if (bonus > 0) {
            balanceManager.addCoins(bonus);
        }
        for (BiConsumer<RoundResult, Integer> listener : roundListeners) {
            listener.accept(round, bonus);
        }
        if (bonus > 0) {
            for (BiConsumer<RoundResult, Integer> listener : bonusListeners) {
                listener.accept(round, bonus);
            }
        }
    }
}
