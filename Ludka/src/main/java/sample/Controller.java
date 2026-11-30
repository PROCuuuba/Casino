package sample;

import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.util.Duration;

import java.net.URL;
import java.time.LocalTime;
import java.util.ResourceBundle;

public class Controller {
    private static final int MAX_LOG_ITEMS = 5;

    @FXML
    private ResourceBundle resources;
    @FXML
    private URL location;
    @FXML
    private Label title;
    @FXML
    private Label labelMonet;
    @FXML
    private Label labelPopitok;
    @FXML
    private Label shar;
    @FXML
    private ListView<String> zhurnal;
    @FXML
    private Button btnPay;
    @FXML
    private Button btnStart;
    @FXML
    private Label status;

    private Player player1;
    private ActionChain action = null;
    private TranslateTransition tryaska;
    private boolean tryasetsya = false;

    @FXML
    void initialize() {
        player1 = new Player("Vasya", 0);
        obnovitLabel();
        sharStil(false);

        tryaska = new TranslateTransition(Duration.millis(70), shar);
        tryaska.setByX(14);
        tryaska.setCycleCount(8);
        tryaska.setAutoReverse(true);
        tryaska.setOnFinished(event -> {
            shar.setTranslateX(0);
            Platform.runLater(() -> {
                klikPoSharu();
                tryasetsya = false;
            });
        });

        shar.setOnMouseClicked(event -> tryasiShar());
    }

    private void tryasiShar() {
        if (action == null) {
            status.setText("Сначала нажми Start!");
            return;
        }
        if (tryasetsya) {
            return;
        }
        tryasetsya = true;
        status.setText("Шар трясется...");
        tryaska.playFromStart();
    }

    private void klikPoSharu() {
        if (action == null) {
            status.setText("Сначала нажми Start!");
            return;
        }

        Handler.pusto = false;
        boolean prodolzhat = action.process();

        // Проверяем исход "Пусто" (если ни один обработчик не перехватил событие)
        if (Handler.pusto) {
            Handler.pusto = false;
            Alert pustoOkno = new Alert(Alert.AlertType.INFORMATION);
            pustoOkno.setTitle("Пусто");
            pustoOkno.setHeaderText("Шар промолчал, ничего не выпало");
            pustoOkno.setContentText("Ход потрачен, играем дальше");
            pustoOkno.showAndWait();
            pishem("Ничего не выпало");
        }

        // Начисляем выигрыш, если он был
        int vyigral = action.getVyigryshSumma();
        if (vyigral > 0) {
            player1.addNumber(vyigral);
            PositiveHandler.vyigryshSumma = 0;
            pishem("Выигрыш +" + vyigral);
        }

        if (prodolzhat) {
            if (ChanceHandler.isBesplatno) {
                ChanceHandler.isBesplatno = false;
                pishem("Бесплатный шанс — крутим еще раз!");
                status.setText("Бесплатный ход! Тряси шар!");
            } else {
                // Списываем 1 монетку только за следующий ход
                if (!spisatMonetku()) {
                    zavershitIgru("Монетки кончились! Игра окончена.", "Монетки кончились");
                } else {
                    pishem("Продолжаем игру (-1 монетка)");
                    status.setText("Ход оплачен. Тряси шар!");
                }
            }
        } else {
            // Игрок нажал "Забрать и уйти" или "Отдохнуть" (или закрыл окно)
            zavershitIgru(
                    "Игра окончена! Попыток было: " + player1.getCount(),
                    "Игрок завершил раунд"
            );
        }

        obnovitLabel();
    }

    public void onPay(ActionEvent actionEvent) {
        player1.addNumber(1);
        obnovitLabel();
        status.setText("Добавлена монетка!");
    }

    public void onStart(ActionEvent actionEvent) {
        if (tryasetsya) {
            return;
        }
        // Списываем 1 монетку за первый бросок при старте
        if (!spisatMonetku()) {
            return;
        }

        ChanceHandler.isBesplatno = false;
        PositiveHandler.vyigryshSumma = 0;
        Handler.pusto = false;

        sharStil(true);
        title.setText("Тряси шар!");
        status.setText("Игра идет... Нажми на шар!");
        action = new ActionChain();
        pishem("Старт игры (-1 монетка)");
    }

    private boolean spisatMonetku() {
        if (!player1.pay(1)) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Недостаточно монет");
            alert.setHeaderText("Средств на счете недостаточно, еще монетку плисс!");
            alert.showAndWait();
            action = null;
            sharStil(false);
            title.setText("Кинь монетку и начни сначала");
            status.setText("Пополни баланс кнопкой Pay");
            return false;
        }
        obnovitLabel();
        return true;
    }

    private void zavershitIgru(String newTitle, String logText) {
        action = null;
        sharStil(false);
        title.setText(newTitle);
        status.setText("Можешь кинуть еще монеток и сыграть снова");
        pishem(logText);
    }

    private void sharStil(boolean igra) {
        String cvet = igra ? "#6a1b9a" : "#757575";
        shar.setStyle("-fx-background-color: " + cvet + "; -fx-background-radius: 100;"
                + " -fx-min-width: 130; -fx-min-height: 130; -fx-alignment: center;"
                + " -fx-font-size: 56; -fx-text-fill: white; -fx-cursor: hand;");
    }

    private void pishem(String tekst) {
        zhurnal.getItems().add(0, LocalTime.now().withNano(0) + "  " + tekst);
        if (zhurnal.getItems().size() > MAX_LOG_ITEMS) {
            zhurnal.getItems().remove(MAX_LOG_ITEMS);
        }
    }

    private void obnovitLabel() {
        labelMonet.setText("Монеток у игрока: " + player1.getNumber());
        labelPopitok.setText("Попыток: " + player1.getCount());
    }
}