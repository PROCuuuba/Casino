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

/**
 * Координатор бонусов игрового зала (выпуск 3).
 * Принимает завершённые раунды от автоматов через {@link RoundReporter},
 * ведёт общую историю раундов, вычисляет бонус активной стратегией и
 * единолично начисляет его через {@link BalanceManager}. Каждый идентификатор
 * раунда обрабатывается ровно один раз — повторное сообщение о результате
 * бонуса не создаёт.
 */
public final class BonusCoordinator {

    private final InMemoryGameHistory history = new InMemoryGameHistory();
    private final Set<Long> processedRoundIds = new HashSet<>();
    private final List<BiConsumer<RoundResult, Integer>> bonusListeners = new CopyOnWriteArrayList<>();
    private final BalanceManager balanceManager = BalanceManager.getInstance();
    private final Consumer<RoundResult> roundListener = this::onRound;
    private HallStrategy strategy;
    private RoundResult lastRound;
    private int lastBonus;

    public BonusCoordinator(HallStrategy initialStrategy) {
        strategy = Objects.requireNonNull(initialStrategy, "initialStrategy");
        RoundReporter.addListener(roundListener);
    }

    /** Отписывается от раундов (окно зала закрыто, тест завершён). */
    public void close() {
        RoundReporter.removeListener(roundListener);
    }

    /** Активная стратегия поощрения; применяется со следующего раунда, прошлые бонусы не пересчитываются. */
    public synchronized void setStrategy(HallStrategy newStrategy) {
        strategy = Objects.requireNonNull(newStrategy, "newStrategy");
    }

    public synchronized HallStrategy getStrategy() {
        return strategy;
    }

    /** Общая история завершённых раундов зала. */
    public GameHistory getHistory() {
        return history;
    }

    public synchronized RoundResult getLastRound() {
        return lastRound;
    }

    public synchronized int getLastBonus() {
        return lastBonus;
    }

    /** Подписка на начисленные бонусы: (раунд, размер бонуса). */
    public void addBonusListener(BiConsumer<RoundResult, Integer> listener) {
        bonusListeners.add(Objects.requireNonNull(listener, "listener"));
    }

    private void onRound(RoundResult round) {
        int bonus;
        synchronized (this) {
            if (!processedRoundIds.add(round.roundId())) {
                return; // повторное сообщение о том же раунде — бонус не начисляем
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
            for (BiConsumer<RoundResult, Integer> listener : bonusListeners) {
                listener.accept(round, bonus);
            }
        }
    }
}
