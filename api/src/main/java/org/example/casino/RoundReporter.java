package org.example.casino;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * Точка согласования автоматов и игрового зала: автомат сообщает о завершённом
 * раунде, зал подписывается и дальше сам ведёт историю и начисляет бонусы.
 * Автоматам не нужно знать ни о стратегиях, ни о балансе бонусов — только
 * сообщить {@link RoundResult}. Повторное сообщение о том же раунде отсеивает
 * координатор по идентификатору раунда.
 */
public final class RoundReporter {

    private static final AtomicLong idSource = new AtomicLong();
    private static final List<Consumer<RoundResult>> listeners = new CopyOnWriteArrayList<>();

    private RoundReporter() {
    }

    /** Выдаёт идентификатор для нового раунда; гарантирует уникальность в пределах сеанса. */
    public static long nextRoundId() {
        return idSource.incrementAndGet();
    }

    /** Сообщает о завершённом раунде всем подписчикам зала. */
    public static void report(RoundResult round) {
        Objects.requireNonNull(round, "round");
        for (Consumer<RoundResult> listener : listeners) {
            listener.accept(round);
        }
    }

    public static void addListener(Consumer<RoundResult> listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public static void removeListener(Consumer<RoundResult> listener) {
        listeners.remove(listener);
    }

    /** Убирает все подписки и сбрасывает счётчик идентификаторов (только для тестов). */
    static void reset() {
        listeners.clear();
        idSource.set(0);
    }
}
