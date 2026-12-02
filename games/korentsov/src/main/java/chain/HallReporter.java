package chain;

import org.example.casino.RoundResult;
import org.example.casino.RoundReporter;
import org.example.casino.Tiket;

final class HallReporter {

    private HallReporter() {
    }

    static void report(int bet, int prize) {
        RoundReporter.report(new RoundResult(RoundReporter.nextRoundId(), Tiket.KORENTSOV.id, bet, prize,
                prize > bet ? RoundResult.Outcome.WIN : RoundResult.Outcome.LOSS));
    }
}
