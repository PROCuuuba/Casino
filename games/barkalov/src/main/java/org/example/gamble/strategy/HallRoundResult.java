package org.example.gamble.strategy;

import java.util.Objects;
import java.util.UUID;

public record HallRoundResult(UUID roundId, String machineId, int stake, int prize, Outcome outcome) {
    public HallRoundResult {
        Objects.requireNonNull(roundId);
        Objects.requireNonNull(outcome);
        if (Objects.requireNonNull(machineId).isBlank() || stake < 0 || prize < 0) {
            throw new IllegalArgumentException("Для результата нужны автомат, ставка и приз");
        }
    }

    public enum Outcome {
        WIN, LOSS, FREE_ROUND, DRAW
    }
}
