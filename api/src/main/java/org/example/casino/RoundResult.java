package org.example.casino;

import java.util.Objects;

/**
 * Единое описание завершённого раунда в терминах игрового зала.
 * Автомат сообщает исход раунда через {@link RoundReporter}; стратегии бонусов
 * и история раундов оперируют только этим типом и не знают внутренних классов игр.
 *
 * @param roundId   уникальный идентификатор раунда, выданный {@link RoundReporter#nextRoundId()}
 * @param machineId идентификатор автомата (совпадает с {@link GameMachine#id()})
 * @param bet       ставка раунда в условных монетах/тикетах (0 для бесплатного раунда)
 * @param prize     начисленный автоматом выигрыш (0 при проигрыше; возврат ставки
 *                  отражается призом, равным ставке)
 * @param outcome   исход раунда из точки зрения зала
 */
public record RoundResult(long roundId, String machineId, int bet, int prize, Outcome outcome) {

    public enum Outcome {
        /** Выигрыш сверх ставки: приз больше ставки. */
        WIN,
        /** Проигрыш или нулевой итог раунда: приз не превышает ставку. */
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

    /** Чистый выигрыш раунда (приз минус ставка). */
    public int net() {
        return prize - bet;
    }
}
