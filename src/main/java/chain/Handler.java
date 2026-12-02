package chain;

import model.Player;

// Базовый класс цепочки обязанностей, передающий запрос следующему обработчику
public abstract class Handler {

    // Колбэк для вывода результата розыгрыша на экран автомата и передачи исхода координатору бонусов
    @FunctionalInterface
    public interface ResultDisplay {
        void showResult(String reels, String resultTitle, String strategyName,
                        String details, boolean win, int bet, int prize);
    }

    private Handler processor;
    protected Player player;
    protected ResultDisplay display;

    // Принимает следующий обработчик в цепочке и ссылку на игрока
    public Handler(Handler processor, Player player) {
        this(processor, player, null);
    }

    // Принимает следующий обработчик, игрока и интерфейс обновления экрана автомата
    public Handler(Handler processor, Player player, ResultDisplay display) {
        this.processor = processor;
        this.player = player;
        this.display = display;
    }

    // Передает запрос дальше по цепочке, если текущий класс его не обработал
    public boolean process(Integer request) {
        if (processor != null) {
            return processor.process(request);
        }
        return true;
    }

    // Передает результат розыгрыша и параметры раунда на экран автомата
    protected void updateScreen(String reels, String resultTitle, String strategyName,
                                String details, boolean win, int bet, int prize) {
        if (display != null) {
            display.showResult(reels, resultTitle, strategyName, details, win, bet, prize);
        }
    }
}
