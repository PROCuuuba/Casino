package sample;

import java.util.ArrayList;
import java.util.List;

public class ComebackBonus {
    private static final int BONUS = 2;
    private final List<Boolean> results = new ArrayList<>();

    public int onRoundFinished(boolean isWin) {
        int bonus = 0;
        int size = results.size();
        if (isWin && size >= 2 && !results.get(size - 1) && !results.get(size - 2)) {
            bonus = BONUS;
        }
        results.add(isWin);
        return bonus;
    }
}