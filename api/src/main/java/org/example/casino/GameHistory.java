package org.example.casino;

import java.util.List;
import java.util.Optional;

/**
 * Доступ к уже завершённым раундам игрового зала.
 * Стратегии бонусов читают историю, но не изменяют её: пополняет историю
 * только координатор зала после защиты от повторной обработки раунда.
 */
public interface GameHistory {

    /** Все завершённые раунды в порядке завершения (неизменяемый снимок). */
    List<RoundResult> rounds();

    /** Число завершённых раундов. */
    default int size() {
        return rounds().size();
    }

    /** Последний завершённый раунд, если раунды уже были. */
    default Optional<RoundResult> lastRound() {
        List<RoundResult> rounds = rounds();
        return rounds.isEmpty() ? Optional.empty() : Optional.of(rounds.get(rounds.size() - 1));
    }
}
