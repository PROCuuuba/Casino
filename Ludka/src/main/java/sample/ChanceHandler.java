package sample;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

public class ChanceHandler extends Handler {
    public static final int CHANCE = 2;
    public static boolean isBesplatno = false;

    public ChanceHandler(Handler processor) {
        super(processor);
    }

    @Override
    public boolean process(Integer request) {
        // Если событие не передано явно, генерируем случайный исход от 1 до 4
        int tip = (request != null && request > 0)
                ? request
                : ThreadLocalRandom.current().nextInt(1, 5);

        if (tip != CHANCE) {
            return super.process(tip);
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Вы проиграли!");
        alert.setHeaderText("Но судьба дает Вам шанс сыграть еще раз бесплатно!");

        ButtonType prinyat = new ButtonType("Принять шанс", ButtonBar.ButtonData.YES);
        ButtonType otkaz = new ButtonType("Не надо, хватит", ButtonBar.ButtonData.NO);
        alert.getButtonTypes().setAll(prinyat, otkaz);

        Optional<ButtonType> option = alert.showAndWait();
        // Безопасная проверка без падения при закрытии окна крестиком
        if (option.isPresent() && option.get().getButtonData() == ButtonBar.ButtonData.YES) {
            isBesplatno = true;
            return true;
        } else {
            isBesplatno = false;
            return false;
        }
    }
}