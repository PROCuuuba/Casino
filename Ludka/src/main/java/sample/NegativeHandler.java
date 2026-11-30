package sample;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

public class NegativeHandler extends Handler {
    public static final int LOSS = 3;

    public NegativeHandler(Handler processor) {
        super(processor);
    }

    @Override
    public boolean process(Integer request) {
        // Генерируем исход один раз на всю цепочку, если он еще не задан
        int tip = (request != null && request > 0)
                ? request
                : ThreadLocalRandom.current().nextInt(1, 5);

        if (tip != LOSS) {
            return super.process(tip);
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Вы проиграли!");
        alert.setHeaderText("Монетка потеряна, но всегда можно отыграться!");

        ButtonType replay = new ButtonType("Продолжить играть", ButtonBar.ButtonData.YES);
        ButtonType vacation = new ButtonType("Отдохнуть", ButtonBar.ButtonData.NO);
        alert.getButtonTypes().setAll(replay, vacation);

        Optional<ButtonType> option = alert.showAndWait();
        return option.isPresent() && option.get().getButtonData() == ButtonBar.ButtonData.YES;
    }
}