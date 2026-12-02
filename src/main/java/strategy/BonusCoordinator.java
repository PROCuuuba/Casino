package strategy;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Координатор бонусных стратегий: ведет общую историю, защищает от повторов и рассчитывает бонус
public class BonusCoordinator {
    private final InMemoryGameHistory history = new InMemoryGameHistory();
    private final Set<Long> processedRoundIds = new HashSet<>();
    private HallStrategy strategy;

    public BonusCoordinator(HallStrategy strategy) {
        this.strategy = strategy;
    }

    public void setStrategy(HallStrategy strategy) {
        this.strategy = strategy;
    }

    public HallStrategy getStrategy() {
        return strategy;
    }

    public GameHistory getHistory() {
        return history;
    }

    // Регистрирует завершенный раунд (единожды по roundId) и возвращает размер начисленного бонуса
    public int processRound(RoundResult result) {
        if (result == null) {
            throw new IllegalArgumentException("Результат раунда не может быть null");
        }
        if (!processedRoundIds.add(result.getRoundId())) {
            return 0;
        }

        history.add(result);
        if (strategy == null) {
            return 0;
        }

        return Math.max(0, strategy.calculateBonus(result, history));
    }

    // Возвращает текущую длину серии побед подряд для отображения прогресса на экране
    public int getCurrentWinStreak() {
        List<RoundResult> rounds = history.getRounds();
        int streak = 0;
        for (int i = rounds.size() - 1; i >= 0; i--) {
            if (rounds.get(i).getOutcome() != RoundResult.Outcome.WIN) {
                break;
            }
            streak++;
        }
        return streak;
    }
}
