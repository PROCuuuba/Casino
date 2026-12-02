package org.example.casino;

import java.util.List;
import java.util.Optional;

public interface GameHistory {

    List<RoundResult> rounds();

    default int size() {
        return rounds().size();
    }

    default Optional<RoundResult> lastRound() {
        List<RoundResult> rounds = rounds();
        return rounds.isEmpty() ? Optional.empty() : Optional.of(rounds.get(rounds.size() - 1));
    }
}
