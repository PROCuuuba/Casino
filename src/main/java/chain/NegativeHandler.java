package chain;

import model.Player;

import java.time.LocalDateTime;

// Обработчик проигрыша (3-е звено): завершает цепочку с финальным перемешиванием через память и наносекунды
public class NegativeHandler extends Handler {

    public NegativeHandler(Handler processor, Player player) {
        super(processor, player);
    }

    public NegativeHandler(Handler processor, Player player, ResultDisplay display) {
        super(processor, player, display);
    }

    // В третий раз перемешивает значение запроса, определяет стратегию и обрабатывает проигрыш
    @Override
    public boolean process(Integer request) {
        long usedRam = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / 512;
        int timePart = LocalDateTime.now().getNano() % 10000;
        int roll = (int) (Math.abs((long) request * 17 + usedRam + timePart) % 100);

        int gamesPlayed = player.getCount();
        int coinsLeft = player.getNumber();

        String strategyName;
        if (gamesPlayed <= 2) {
            strategyName = "Дать надежду (новичок)";
        } else if (coinsLeft == 0) {
            strategyName = "Удержать (0 монет)";
        } else if (gamesPlayed >= 6) {
            strategyName = "Обобрать (азартный игрок)";
        } else {
            strategyName = "Стандартный баланс";
        }

        String reels = (roll % 2 == 0) ? "[ X ] [ X ] [ X ]" : "[ 0 ] [ X ] [ 0 ]";

        updateScreen(
                reels,
                "ПРОИГРЫШ!",
                strategyName,
                "Ставка сгорела. Баланс: " + player.getNumber(),
                false,
                1,
                0
        );

        return true;
    }
}
