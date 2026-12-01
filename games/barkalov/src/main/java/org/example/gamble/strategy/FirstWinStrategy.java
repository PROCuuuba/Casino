package org.example.gamble.strategy;

import java.util.List;

import static org.example.gamble.strategy.HallRoundResult.Outcome.WIN;

public final class FirstWinStrategy implements HallStrategy {
    private static final int BONUS = 3;

    @Override
    public int calculateBonus(HallRoundResult current, List<HallRoundResult> previousRounds) {
        return current.outcome() == WIN && !hasWin(previousRounds) ? BONUS : 0;
    }

    private boolean hasWin(List<HallRoundResult> history) {
        return history.stream().anyMatch(round -> round.outcome() == WIN);
    }
}
