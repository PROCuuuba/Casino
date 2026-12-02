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
import org.example.casino.RoundReporter;
import org.example.casino.RoundResult;
import org.example.casino.Tiket;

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
    private Label labelTiket;
    @FXML
    private Label labelPopitok;
    @FXML
    private Label shar;
    @FXML
    private ListView<String> zhurnal;
    @FXML
    private Button btnPay;
    @FXML
    private Button btnNazad;
    @FXML
    private Button btnStart;
    @FXML
    private Label status;

    private Player player1;
    private ActionChain action = null;
    private TranslateTransition tryaska;
    private boolean tryasetsya = false;
    private boolean freeRoundPending = false;

    @FXML
    void initialize() {
        player1 = new Player("Vasya", 0);
        labelTiket.setStyle(Tiket.CHERNYH.metka());
        btnPay.setStyle(Tiket.CHERNYH.knopka());
        btnNazad.setStyle(Tiket.CHERNYH.knopka());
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

        boolean free = freeRoundPending;
        freeRoundPending = false;
        Handler.pusto = false;
        boolean prodolzhat = action.process();

        if (Handler.pusto) {
            Handler.pusto = false;
            Alert pustoOkno = new Alert(Alert.AlertType.INFORMATION);
            pustoOkno.setTitle("Пусто");
            pustoOkno.setHeaderText("Шар промолчал, ничего не выпало");
            pustoOkno.setContentText("Ход потрачен, играем дальше");
            pustoOkno.showAndWait();
            pishem("Ничего не выпало");
        }

        int vyigral = action.getVyigryshSumma();
        if (vyigral > 0) {
            player1.addNumber(vyigral);
            PositiveHandler.vyigryshSumma = 0;
            pishem("Выигрыш +" + vyigral + " тик.");
        }

        if (ChanceHandler.isBesplatno) {
            freeRoundPending = true;
        }
        reportRound(free ? 0 : 1, Math.max(vyigral, 0));

        if (prodolzhat) {
            if (ChanceHandler.isBesplatno) {
                ChanceHandler.isBesplatno = false;
                pishem("Бесплатный шанс — крутим еще раз!");
                status.setText("Бесплатный ход! Тряси шар!");
            } else {
                if (!spisatTiket()) {
                    zavershitIgru("Тикеты кончились! Игра окончена.", "Тикеты кончились");
                } else {
                    pishem("Продолжаем игру (-1 тикет)");
                    status.setText("Ход оплачен. Тряси шар!");
                }
            }
        } else {
            zavershitIgru(
                    "Игра окончена! Попыток было: " + player1.getCount(),
                    "Игрок завершил раунд"
            );
        }

        obnovitLabel();
    }

    public void onPay(ActionEvent actionEvent) {
        if (player1.obmenyat(1)) {
            status.setText("Монетка обменяна на тикет!");
        } else {
            status.setText("В зале нет монеток для обмена!");
        }
        obnovitLabel();
    }

    public void onNazad(ActionEvent actionEvent) {
        if (player1.obmenyatNazad(1)) {
            status.setText("Тикет обменян на монетку!");
        } else {
            status.setText("Тикетов нет!");
        }
        obnovitLabel();
    }

    public void onStart(ActionEvent actionEvent) {
        if (tryasetsya) {
            return;
        }
        if (!spisatTiket()) {
            return;
        }

        ChanceHandler.isBesplatno = false;
        PositiveHandler.vyigryshSumma = 0;
        Handler.pusto = false;
        freeRoundPending = false;

        sharStil(true);
        title.setText("Тряси шар!");
        status.setText("Игра идет...");
        action = new ActionChain();
        pishem("Старт игры (-1 тикет)");
    }

    private boolean spisatTiket() {
        if (!player1.pay(1)) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Недостаточно тикетов");
            alert.setHeaderText("Тикетов нет, обменяй монетку на тикет плисс!");
            alert.show();
            action = null;
            sharStil(false);
            title.setText("Обменяй монетку на тикет и начни сначала");
            status.setText("Обменяй монетку кнопкой «Монета → тикет»");
            return false;
        }
        obnovitLabel();
        return true;
    }

    private void zavershitIgru(String newTitle, String logText) {
        action = null;
        sharStil(false);
        title.setText(newTitle);
        status.setText("Можешь обменять еще монетку на тикет и сыграть снова");
        pishem(logText);
    }

    private void reportRound(int bet, int prize) {
        RoundReporter.report(new RoundResult(
                RoundReporter.nextRoundId(),
                Tiket.CHERNYH.id,
                bet,
                prize,
                prize > bet ? RoundResult.Outcome.WIN : RoundResult.Outcome.LOSS
        ));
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
        labelMonet.setText("Монеток в зале: " + player1.getMonety());
        labelTiket.setText("Тикетов: " + player1.getNumber());
        labelPopitok.setText("Попыток: " + player1.getCount());
    }
}
