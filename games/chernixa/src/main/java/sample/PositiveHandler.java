package sample;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.InputStream;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

public class PositiveHandler extends Handler {
    public static final int SUCCESS = 1;
    public static int vyigryshSumma = 0;

    public PositiveHandler(Handler processor) {
        super(processor);
    }

    @Override
    public boolean process(Integer request) {
        int tip = (request != null && request > 0)
                ? request
                : ThreadLocalRandom.current().nextInt(1, 5);

        if (tip != SUCCESS) {
            return super.process(tip);
        }

        vyigryshSumma = ThreadLocalRandom.current().nextInt(1, 5);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Вы выиграли!");
        alert.setHeaderText("Поздравляю! Вам доступно " + vyigryshSumma + " тикетов!");
        alert.setContentText("Что будем делать?");

        InputStream imgStream = getClass().getResourceAsStream("images/monetka.jpg");
        if (imgStream != null) {
            ImageView kartinka = new ImageView(new Image(imgStream));
            kartinka.setFitWidth(90);
            kartinka.setPreserveRatio(true);
            alert.setGraphic(kartinka);
        }

        ButtonType zabrat = new ButtonType("Забрать и уйти", ButtonBar.ButtonData.NO);
        ButtonType igratDalshe = new ButtonType("Играть дальше на выигранное", ButtonBar.ButtonData.YES);
        alert.getButtonTypes().setAll(igratDalshe, zabrat);

        Optional<ButtonType> option = alert.showAndWait();
        return option.isPresent() && option.get().getButtonData() == ButtonBar.ButtonData.YES;
    }
}
