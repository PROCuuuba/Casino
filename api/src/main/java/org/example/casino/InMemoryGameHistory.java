package org.example.casino;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public final class InMemoryGameHistory implements GameHistory {

    private final CopyOnWriteArrayList<RoundResult> rounds = new CopyOnWriteArrayList<>();

    public void add(RoundResult round) {
        rounds.add(round);
    }

    @Override
    public List<RoundResult> rounds() {
        return List.copyOf(rounds);
    }

    public void clear() {
        rounds.clear();
    }
}
