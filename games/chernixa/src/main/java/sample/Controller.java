package sample;
import javafx.fxml.FXML;
import org.example.casino.Tiket;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.event.ActionEvent;
import java.net.URL;
import java.util.ResourceBundle;
public class Controller {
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
    private Button btnNazad;
    @FXML
    private Label labelPopitok;
    @FXML
    private ImageView mesh1;
    @FXML
    private ImageView mesh2;
    @FXML
    private ImageView mesh3;
    @FXML
    private ImageView view;
    @FXML
    private Button btnPay;
    @FXML
    private Button btnStart;
    @FXML
    private Label status;
    Player player1;
    ActionChain action = null;
    Image kartinkaMoneta;
    Image kartinkaMeshki;
    boolean freeRoundPending;
    @FXML
    void initialize() {
        kartinkaMoneta = new Image(getClass().getResourceAsStream("images/monetka.jpg"));
        kartinkaMeshki = new Image(getClass().getResourceAsStream("images/meshochki.png"));
        view.setImage(kartinkaMoneta);
        player1 = new Player("Vasya", 0);
        labelTiket.setStyle(Tiket.CHERNYH.metka());
        btnPay.setStyle(Tiket.CHERNYH.knopka());
        btnNazad.setStyle(Tiket.CHERNYH.knopka());
        obnovitLabel();
        mesh1.setImage(kartinkaMeshki);
        mesh2.setImage(kartinkaMeshki);
        mesh3.setImage(kartinkaMeshki);
        mesh1.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> klikPoMeshku());
        mesh2.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> klikPoMeshku());
        mesh3.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> klikPoMeshku());
        view.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> klikPoMeshku());
    }
    private void klikPoMeshku() {
        if (action == null) {
            status.setText("Сначала нажми Start!");
            return;
        }
        boolean free = freeRoundPending;
        freeRoundPending = false;
        boolean prodolzhat = action.process();
        int vyigral = action.getVyigryshSumma();
        if (vyigral > 0) {
            player1.addNumber(vyigral);
            PositiveHandler.vyigryshSumma = 0;
        }
        if (ChanceHandler.isBesplatno) {
            freeRoundPending = true; // этот раунд проигран, следующий бесплатный
        }
        reportRound(free ? 0 : 1, Math.max(vyigral, 0));
        if (prodolzhat) {
            if (ChanceHandler.isBesplatno) {
                ChanceHandler.isBesplatno = false;
            } else {
                if (!init()) {
                    action = null;
                }
            }
        } else {
            action = null;
            view.setImage(kartinkaMoneta);
            title.setText("Игра окончена! Попыток было: " + player1.getCount());
            status.setText("Можешь обменять еще монетку на тикет и сыграть снова");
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
        if (!init()) return;
        view.setImage(kartinkaMeshki);
        title.setText("Выбери мешочек!");
        status.setText("Игра идет...");
        action = new ActionChain();
    }
    public boolean init() {
        if (!player1.pay(1)) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setHeaderText("Тикетов нет, обменяй монетку на тикет плисс!");
            alert.show();
            action = null;
            view.setImage(kartinkaMoneta);
            title.setText("Обменяй монетку на тикет и начни сначала");
            return false;
        } else {
            obnovitLabel();
            return true;
        }
    }
    // сообщаем залу исход раунда: ставка 1 тикет, бесплатный раунд после шанса — 0
    private void reportRound(int bet, int prize) {
        org.example.casino.RoundReporter.report(new org.example.casino.RoundResult(
                org.example.casino.RoundReporter.nextRoundId(), org.example.casino.Tiket.CHERNYH.id, bet, prize,
                prize > bet ? org.example.casino.RoundResult.Outcome.WIN
                        : org.example.casino.RoundResult.Outcome.LOSS));
    }
    private void obnovitLabel() {
        labelMonet.setText("Монеток в зале: " + player1.getMonety());
        labelTiket.setText("Тикетов: " + player1.getNumber());
        labelPopitok.setText("Попыток: " + player1.getCount());
    }
}
