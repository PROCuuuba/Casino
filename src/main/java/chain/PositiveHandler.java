package chain;

import model.Player;

import java.time.LocalDateTime;

// Обработчик выигрыша (1-е звено): смешивает входной запрос с памятью и временем и решает судьбу выигрыша
public class PositiveHandler extends Handler {
    private static final int WIN_REWARD = 2;

    public PositiveHandler(Handler processor, Player player) {
        super(processor, player);
    }

    public PositiveHandler(Handler processor, Player player, ResultDisplay display) {
        super(processor, player, display);
    }

    // Рандомизирует запрос через свободную память JVM и микросекунды, проверяя стратегию по пути
    @Override
    public boolean process(Integer request) {
        long freeRamKb = Runtime.getRuntime().freeMemory() / 1024;
        int timeMicros = LocalDateTime.now().getNano() / 1000;
        int roll = (int) (Math.abs((long) request + freeRamKb + timeMicros) % 100);

        int gamesPlayed = player.getCount();
        int coinsLeft = player.getNumber();

        String strategyName;

        if (gamesPlayed <= 2) {
            strategyName = "Дать надежду (новичок)";
            if (roll >= 65) {
                return super.process(roll);
            }
        } else if (coinsLeft == 0) {
            // При 0 монет передаем измененный запрос дальше для проверки удержания в ChanceHandler
            return super.process(roll);
        } else if (gamesPlayed >= 6) {
            strategyName = "Обобрать (азартный игрок)";
            if (roll < 90) {
                return super.process(roll);
            }
        } else {
            strategyName = "Стандартный баланс";
            int currentType = 1 + (roll % ActionChain.NUMHANDLER);
            if (currentType != ActionChain.SUCCESS) {
                return super.process(roll);
            }
        }

        player.addNumber(WIN_REWARD);

        updateScreen(
                "[ 7 ] [ 7 ] [ 7 ]",
                "ВЫИГРЫШ! +2 МОН.",
                strategyName,
                "Баланс: " + player.getNumber() + " монет",
                true,
                1,
                WIN_REWARD
        );

        return true;
    }
}
