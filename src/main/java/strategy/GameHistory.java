package strategy;

import java.util.List;

// Контракт доступа к истории завершенных раундов игрового зала
public interface GameHistory {
    List<RoundResult> getRounds();

    int size();
}
