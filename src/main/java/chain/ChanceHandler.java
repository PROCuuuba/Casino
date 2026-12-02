package chain;

import model.Player;

import java.time.LocalDateTime;

// Обработчик бесплатного шанса (2-е звено): дополнительно перемешивает запрос с адресом объекта и датой/временем
public class ChanceHandler extends Handler {

    public ChanceHandler(Handler processor, Player player) {
        super(processor, player);
    }

    public ChanceHandler(Handler processor, Player player, ResultDisplay display) {
        super(processor, player, display);
    }

    // Повторно рандомизирует запрос от предыдущего звена и решает, дать ли бесплатный шанс
    @Override
    public boolean process(Integer request) {
        int objectHash = System.identityHashCode(new Object());
        LocalDateTime now = LocalDateTime.now();
        int dateTimeMix = now.getDayOfYear() * 100 + now.getSecond() + (now.getNano() / 100);
        int roll = (int) (Math.abs((long) request * 31 + objectHash + dateTimeMix) % 100);

        int gamesPlayed = player.getCount();
        int coinsLeft = player.getNumber();

        String strategyName;

        if (gamesPlayed <= 2) {
            strategyName = "Дать надежду (новичок)";
        } else if (coinsLeft == 0) {
            strategyName = "Удержать (0 монет)";
            if (roll >= 60) {
                return super.process(roll);
            }
        } else if (gamesPlayed >= 6) {
            strategyName = "Обобрать (азартный игрок)";
            if (roll < 70 || roll >= 90) {
                return super.process(roll);
            }
        } else {
            strategyName = "Стандартный баланс";
            int currentType = 1 + (roll % ActionChain.NUMHANDLER);
            if (currentType != ActionChain.CHANCE) {
                return super.process(roll);
            }
        }

        player.addNumber(1);

        updateScreen(
                "[BAR] [BAR] [ ? ]",
                "ШАНС! БЕСПЛ. ХОД",
                strategyName,
                "Возврат 1 мон. Баланс: " + player.getNumber(),
                false,
                1,
                1
        );

        return true;
    }
}
