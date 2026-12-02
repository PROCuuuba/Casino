package org.example.casino;

import java.util.Objects;

public record RoundResult(long roundId, String machineId, int bet, int prize, Outcome outcome) {

    public enum Outcome {
        WIN,
        LOSS
    }

    public RoundResult {
        if (roundId <= 0) {
            throw new IllegalArgumentException("Идентификатор раунда должен быть положительным");
        }
        if (machineId == null || machineId.isBlank()) {
            throw new IllegalArgumentException("Раунд должен указывать автомат");
        }
        if (bet < 0) {
            throw new IllegalArgumentException("Ставка не может быть отрицательной");
        }
        if (prize < 0) {
            throw new IllegalArgumentException("Выигрыш не может быть отрицательным");
        }
        machineId = Objects.requireNonNull(machineId, "machineId");
    }

    public int net() {
        return prize - bet;
    }
}
