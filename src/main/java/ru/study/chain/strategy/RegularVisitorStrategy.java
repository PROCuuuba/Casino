package ru.study.chain.strategy;

import org.example.casino.GameHistory;
import org.example.casino.HallStrategy;
import org.example.casino.RoundResult;

import java.util.List;
import java.util.Objects;

public final class RegularVisitorStrategy implements HallStrategy {
    private static final int INTERVAL = 5;
    private static final int BONUS = 2;

    @Override
    public String getName() {
        return "Постоянный посетитель";
    }

    @Override
    public int calculateBonus(RoundResult current, GameHistory history) {
        Objects.requireNonNull(current, "current");
        Objects.requireNonNull(history, "history");
        List<RoundResult> rounds = history.rounds();
        if (rounds.isEmpty() || !rounds.getLast().equals(current)) return 0;
        return rounds.size() % INTERVAL == 0 ? BONUS : 0;
    }
}
