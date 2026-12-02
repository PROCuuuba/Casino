package org.example.casino;

public interface HallStrategy {

    String getName();

    int calculateBonus(RoundResult current, GameHistory history);
}
