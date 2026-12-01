package org.example.casino;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Простая история раундов в памяти: для учебной модели база данных не требуется.
 * Потокобезопасна, чтобы координатор мог принимать раунды из потока JavaFX.
 */
public final class InMemoryGameHistory implements GameHistory {

    private final CopyOnWriteArrayList<RoundResult> rounds = new CopyOnWriteArrayList<>();

    /** Фиксирует завершённый раунд в конце истории. */
    public void add(RoundResult round) {
        rounds.add(round);
    }

    @Override
    public List<RoundResult> rounds() {
        return List.copyOf(rounds);
    }

    /** Очищает историю (начало нового сеанса). */
    public void clear() {
        rounds.clear();
    }
}
