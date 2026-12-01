package ru.study.chain;

import org.example.casino.BalanceManager;
import org.example.casino.RoundReporter;
import org.example.casino.RoundResult;
import org.example.casino.Tiket;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Сквозная проверка контракта выпуска 3: раунд реального автомата сообщается
 * игровому залу через {@link RoundReporter} с идентификатором автомата, ставкой,
 * призом и исходом. Координатор бонусов зала работает с этим сообщением независимо
 * от того, какой модуль его сформировал (AT3.1).
 */
class RouletteRoundReportingTest {

    private final BalanceManager balance = BalanceManager.getInstance();
    private final List<RoundResult> reported = new ArrayList<>();

    @BeforeEach
    void subscribeAndTopUp() {
        RoundReporter.addListener(reported::add);
        if (balance.getTickets(Tiket.PUTILIN) < 10) {
            balance.addTickets(Tiket.PUTILIN, 10 - balance.getTickets(Tiket.PUTILIN));
        }
    }

    @AfterEach
    void unsubscribe() {
        RoundReporter.removeListener(reported::add);
    }

    @Test
    void winningRoundIsReportedWithBetPrizeAndOutcome() {
        RouletteGame game = gameLandingOn(0); // красный сектор
        RouletteGame.SpinResult spin = game.play(BetColor.RED, 10);
        assertEquals(1, reported.size());
        RoundResult round = reported.getFirst();
        assertTrue(round.roundId() > 0);
        assertEquals(Tiket.PUTILIN.id, round.machineId());
        assertEquals(10, round.bet());
        assertEquals(spin.payout(), round.prize());
        assertEquals(RoundResult.Outcome.WIN, round.outcome());
    }

    @Test
    void losingRoundIsReportedAsLossWithoutPrize() {
        RouletteGame game = gameLandingOn(1); // чёрный сектор
        game.play(BetColor.RED, 10);
        assertEquals(1, reported.size());
        RoundResult round = reported.getFirst();
        assertEquals(0, round.prize());
        assertEquals(RoundResult.Outcome.LOSS, round.outcome());
    }

    @Test
    void everyPlayReportsExactlyOneRoundWithUniqueId() {
        RouletteGame game = new RouletteGame(new Random(7));
        game.play(BetColor.RED, 1);
        game.play(BetColor.BLACK, 2);
        game.play(BetColor.GREEN, 3);
        assertEquals(3, reported.size());
        assertEquals(3, reported.stream().map(RoundResult::roundId).distinct().count());
        assertTrue(reported.stream().allMatch(round -> round.machineId().equals(Tiket.PUTILIN.id)));
    }

    private RouletteGame gameLandingOn(int sector) {
        return new RouletteGame(new Random() {
            @Override
            public int nextInt(int bound) {
                assertEquals(9, bound);
                return sector;
            }
        });
    }
}
