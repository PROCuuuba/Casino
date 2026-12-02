package strategy;

import java.util.List;

// Вариант 1: «Серия побед» — после трех выигрышных раундов подряд начисляется бонус 3 монеты
public class WinStreakStrategy implements HallStrategy {
    public static final int STREAK_LENGTH = 3;
    public static final int BONUS_AMOUNT = 3;

    @Override
    public String getName() {
        return "Серия побед";
    }

    // Подсчитывает серию побед подряд по всем автоматам с конца истории и предлагает бонус при кратности трем
    @Override
    public int calculateBonus(RoundResult current, GameHistory history) {
        if (current == null || history == null || current.getOutcome() != RoundResult.Outcome.WIN) {
            return 0;
        }

        List<RoundResult> rounds = history.getRounds();
        int streak = 0;
        for (int i = rounds.size() - 1; i >= 0; i--) {
            if (rounds.get(i).getOutcome() != RoundResult.Outcome.WIN) {
                break;
            }
            streak++;
        }

        return (streak > 0 && streak % STREAK_LENGTH == 0) ? BONUS_AMOUNT : 0;
    }
}
