package strategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Реализация истории завершенных раундов в памяти приложения
public class InMemoryGameHistory implements GameHistory {
    private final List<RoundResult> rounds = new ArrayList<>();

    public void add(RoundResult round) {
        if (round == null) {
            throw new IllegalArgumentException("Результат раунда не может быть null");
        }
        rounds.add(round);
    }

    @Override
    public List<RoundResult> getRounds() {
        return Collections.unmodifiableList(new ArrayList<>(rounds));
    }

    @Override
    public int size() {
        return rounds.size();
    }
}
