package strategy;

// Неизменяемое описание завершенного игрового раунда для анализа стратегиями зала
public final class RoundResult {

    public enum Outcome {
        WIN,
        LOSS
    }

    private final long roundId;
    private final String machineId;
    private final int bet;
    private final int prize;
    private final Outcome outcome;

    public RoundResult(long roundId, String machineId, int bet, int prize, Outcome outcome) {
        if (roundId <= 0) {
            throw new IllegalArgumentException("Идентификатор раунда должен быть положительным");
        }
        if (machineId == null || machineId.trim().isEmpty()) {
            throw new IllegalArgumentException("Идентификатор автомата не может быть пустым");
        }
        if (bet < 0 || prize < 0) {
            throw new IllegalArgumentException("Ставка и приз не могут быть отрицательными");
        }
        if (outcome == null) {
            throw new IllegalArgumentException("Исход раунда обязателен");
        }
        this.roundId = roundId;
        this.machineId = machineId;
        this.bet = bet;
        this.prize = prize;
        this.outcome = outcome;
    }

    public long getRoundId() {
        return roundId;
    }

    public String getMachineId() {
        return machineId;
    }

    public int getBet() {
        return bet;
    }

    public int getPrize() {
        return prize;
    }

    public Outcome getOutcome() {
        return outcome;
    }
}
