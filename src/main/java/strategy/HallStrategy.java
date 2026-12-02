package strategy;

// Общий интерфейс стратегии поощрения игроков на уровне всего игрового зала
public interface HallStrategy {
    String getName();

    int calculateBonus(RoundResult current, GameHistory history);
}
