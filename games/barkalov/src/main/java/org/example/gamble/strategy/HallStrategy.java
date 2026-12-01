package org.example.gamble.strategy;

import java.util.List;

public interface HallStrategy {
    int calculateBonus(HallRoundResult current, List<HallRoundResult> previousRounds);
}
