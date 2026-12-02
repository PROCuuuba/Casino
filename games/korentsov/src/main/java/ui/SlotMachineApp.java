package ui;

import chain.ActionChain;
import javafx.application.Application;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import model.Player;
import org.example.casino.CoinIcon;
import org.example.casino.Tiket;

import java.io.InputStream;
import java.util.Objects;

public class SlotMachineApp extends Application {
    private static final double MACHINE_WIDTH = 418;
    private static final double MACHINE_HEIGHT = 560;

    private Player player1;
    private ActionChain action = null;
    private boolean roundPaid = false;

    private ImageView view;
    private Image coinSplashImage;
    private Image slotMachineImage;

    private Label lblBalance;
    private Label lblGamesCount;
    private Label lblHint;
    private Button btnStop;

    private Label lblScreenReels;
    private HBox coinReels;
    private Label lblScreenResult;
    private Label lblScreenStrategy;
    private Label lblScreenDetails;

    @Override
    public void start(Stage primaryStage) {
        prepare(primaryStage);
        primaryStage.show();
    }

    void prepare(Stage primaryStage) {
        primaryStage.setTitle("Игровой автомат — Цепочка обязанностей");
        player1 = new Player("Николай", 1);

        coinSplashImage = loadPngImage("/splash.png");
        slotMachineImage = loadPngImage("/slot_machine.png");

        view = new ImageView(coinSplashImage);
        view.setFitWidth(MACHINE_WIDTH);
        view.setFitHeight(MACHINE_HEIGHT);
        view.setPreserveRatio(true);
        view.setSmooth(false);
        view.setCursor(Cursor.HAND);

        view.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
            if (action == null) return;
            if (!roundPaid && !initRound()) return;

            roundPaid = false;
            action.process();
            updateStatsUI();

            lblHint.setText(player1.getNumber() > 0
                    ? "Кликните по автомату для нового спина или «Завершить»."
                    : "Тикетов: 0. Обменяйте монетку или нажмите «Завершить».");
        });

        VBox screenOverlay = createMachineScreenOverlay();
        Pane machinePane = new Pane(view, screenOverlay);
        machinePane.setPrefSize(MACHINE_WIDTH, MACHINE_HEIGHT);
        machinePane.setMinSize(MACHINE_WIDTH, MACHINE_HEIGHT);
        machinePane.setMaxSize(MACHINE_WIDTH, MACHINE_HEIGHT);

        lblBalance = new Label();
        lblBalance.setFont(Font.font("System", FontWeight.BOLD, 16));
        lblBalance.setTextFill(Color.web("#FFD700"));

        lblGamesCount = new Label();
        lblGamesCount.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));
        lblGamesCount.setTextFill(Color.web("#E0F2F1"));

        HBox statsBox = new HBox(30, lblBalance, lblGamesCount);
        statsBox.setAlignment(Pos.CENTER);
        statsBox.setPadding(new Insets(10, 14, 10, 14));
        statsBox.setStyle("-fx-background-color: #1E2225; -fx-border-color: #D4AF37; -fx-border-width: 0 0 2 0;");

        lblHint = new Label("Нажмите «Начать игру», чтобы испытать удачу!");
        lblHint.setFont(Font.font("System", FontWeight.SEMI_BOLD, 14));
        lblHint.setTextFill(Color.web("#F0F4F8"));

        String exchangeStyle = "-fx-font-size: 12px; -fx-background-color: #FFD700; -fx-text-fill: #1A1A1A; "
                + "-fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 7 10 7 10;";
        Button btnPay = new Button("Монета → тикет");
        btnPay.setStyle(exchangeStyle);
        btnPay.setCursor(Cursor.HAND);
        btnPay.setOnAction(this::onPay);

        Button btnNazad = new Button("Тикет в монетку");
        btnNazad.setStyle(exchangeStyle);
        btnNazad.setCursor(Cursor.HAND);
        btnNazad.setOnAction(this::onNazad);

        Button btnStart = new Button("Начать игру");
        btnStart.setStyle("-fx-font-size: 12px; -fx-background-color: #43A047; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 7 12 7 12;");
        btnStart.setCursor(Cursor.HAND);
        btnStart.setOnAction(this::onStart);

        btnStop = new Button("Завершить");
        btnStop.setStyle("-fx-font-size: 12px; -fx-background-color: #E53935; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 7 12 7 12;");
        btnStop.setCursor(Cursor.HAND);
        btnStop.setDisable(true);
        btnStop.setOnAction(this::onStop);

        HBox controlsBox = new HBox(10, btnPay, btnNazad, btnStart, btnStop);
        controlsBox.setAlignment(Pos.CENTER);
        controlsBox.setPadding(new Insets(10, 14, 14, 14));

        VBox centerBox = new VBox(8, lblHint, machinePane);
        centerBox.setAlignment(Pos.CENTER);
        centerBox.setPadding(new Insets(10, 12, 4, 12));

        BorderPane root = new BorderPane();
        root.setTop(statsBox);
        root.setCenter(centerBox);
        root.setBottom(controlsBox);
        root.setStyle("-fx-background-color: #282C2F;");

        updateStatsUI();
        showCoinReels(
                "ВСТАВЬТЕ ТИКЕТ",
                "Автомат готов к игре",
                "Нажмите «Начать игру»"
        );

        Scene scene = new Scene(root, 560, 710);
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
    }

    private Image loadPngImage(String resourcePath) {
        InputStream stream = Objects.requireNonNull(
                getClass().getResourceAsStream(resourcePath),
                "Не найден ресурс изображения: " + resourcePath
        );
        return new Image(stream);
    }

    private VBox createMachineScreenOverlay() {
        lblScreenReels = new Label();
        lblScreenReels.setFont(Font.font("Consolas", FontWeight.BOLD, 14));
        lblScreenReels.setTextAlignment(TextAlignment.CENTER);
        lblScreenReels.setWrapText(false);
        coinReels = new HBox(8, new CoinIcon(14), new CoinIcon(14), new CoinIcon(14));

        lblScreenResult = new Label();
        lblScreenResult.setFont(Font.font("System", FontWeight.BOLD, 12));
        lblScreenResult.setTextAlignment(TextAlignment.CENTER);
        lblScreenResult.setWrapText(false);

        lblScreenStrategy = new Label();
        lblScreenStrategy.setFont(Font.font("System", FontWeight.SEMI_BOLD, 10.5));
        lblScreenStrategy.setTextFill(Color.web("#80CBC4"));
        lblScreenStrategy.setTextAlignment(TextAlignment.CENTER);
        lblScreenStrategy.setWrapText(false);

        lblScreenDetails = new Label();
        lblScreenDetails.setFont(Font.font("System", 10.5));
        lblScreenDetails.setTextFill(Color.web("#CFD8DC"));
        lblScreenDetails.setTextAlignment(TextAlignment.CENTER);
        lblScreenDetails.setWrapText(false);

        VBox overlay = new VBox(3, lblScreenReels, lblScreenResult, lblScreenStrategy, lblScreenDetails);
        overlay.setAlignment(Pos.CENTER);
        overlay.setPadding(new Insets(5, 6, 5, 6));
        overlay.setLayoutX(101);
        overlay.setLayoutY(192);
        overlay.setPrefSize(204, 139);
        overlay.setMaxSize(204, 139);
        overlay.setMouseTransparent(true);
        overlay.setStyle("-fx-background-color: rgba(24, 38, 37, 0.90); -fx-background-radius: 6; -fx-border-color: #5D7A78; -fx-border-width: 1.5; -fx-border-radius: 6;");
        return overlay;
    }

    private void updateMachineScreen(String reels, String resultTitle, String strategyName, String details) {
        lblScreenReels.setGraphic(null);
        lblScreenReels.setText(reels);
        lblScreenResult.setText(resultTitle);
        lblScreenStrategy.setText(strategyName);
        lblScreenDetails.setText(details);

        if (resultTitle.contains("ВЫИГРЫШ")) {
            lblScreenReels.setTextFill(Color.web("#FFD700"));
            lblScreenResult.setTextFill(Color.web("#7CFF6B"));
        } else if (resultTitle.contains("ШАНС")) {
            lblScreenReels.setTextFill(Color.web("#4DD0E1"));
            lblScreenResult.setTextFill(Color.web("#FFD166"));
        } else if (resultTitle.contains("ПРОИГРЫШ") || resultTitle.contains("НЕТ ТИКЕТОВ")) {
            lblScreenReels.setTextFill(Color.web("#FF6B6B"));
            lblScreenResult.setTextFill(Color.web("#FF8A80"));
        } else {
            lblScreenReels.setTextFill(Color.web("#FFD700"));
            lblScreenResult.setTextFill(Color.web("#E0F2F1"));
        }

        updateStatsUI();
    }

    private void showCoinReels(String resultTitle, String strategyName, String details) {
        updateMachineScreen("", resultTitle, strategyName, details);
        lblScreenReels.setGraphic(coinReels);
    }

    public void onPay(ActionEvent actionEvent) {
        if (!player1.obmenyat(1)) {
            lblHint.setText("В зале нет монет для обмена!");
            return;
        }
        updateStatsUI();
        if (action == null) {
            lblHint.setText("Монетка обменяна на тикет! Нажмите «Начать игру».");
            showCoinReels(
                    "ТИКЕТ ПРИНЯТ",
                    "Тикетов: " + player1.getNumber(),
                    "Нажмите «Начать игру»"
            );
        } else {
            lblHint.setText("Монетка обменяна на тикет! Кликните по автомату.");
        }
    }

    public void onStart(ActionEvent actionEvent) {
        if (!initRound()) return;
        roundPaid = true;
        view.setImage(slotMachineImage);
        action = new ActionChain(player1, this::updateMachineScreen);
        btnStop.setDisable(false);
        lblHint.setText("Кликните по игровому автомату для розыгрыша!");
        updateMachineScreen(
                "[ ? ] [ ? ] [ ? ]",
                "АВТОМАТ ГОТОВ",
                "Раунд №" + player1.getCount(),
                "Кликните по автомату!"
        );
        updateStatsUI();
    }

    public void onStop(ActionEvent actionEvent) {
        action = null;
        roundPaid = false;
        btnStop.setDisable(true);
        view.setImage(coinSplashImage);
        lblHint.setText("Игра окончена. Нажмите «Начать игру» для нового раунда.");
        showCoinReels(
                "ИГРА ОКОНЧЕНА",
                "Итого тикетов: " + player1.getNumber(),
                "Нажмите «Начать игру»"
        );
        updateStatsUI();
    }

    public boolean initRound() {
        if (!player1.pay(1)) {
            action = null;
            roundPaid = false;
            btnStop.setDisable(true);
            view.setImage(coinSplashImage);
            lblHint.setText("Тикетов нет! Обменяйте монетку на тикет.");
            updateMachineScreen(
                    "[ ! ] [ ! ] [ ! ]",
                    "НЕТ ТИКЕТОВ",
                    "Тикетов: 0",
                    "Нажмите «Монета → тикет»"
            );
            updateStatsUI();
            return false;
        }
        return true;
    }

    public void onNazad(ActionEvent actionEvent) {
        if (!player1.obmenyatNazad(1)) {
            lblHint.setText("Тикетов нет!");
            return;
        }
        updateStatsUI();
        lblHint.setText("Тикет обменян на монетку!");
        if (action == null) {
            showCoinReels(
                    "ВОЗВРАТ В МОНЕТЫ",
                    "Тикетов: " + player1.getNumber(),
                    "Нажмите «Начать игру»"
            );
        }
    }

    private void updateStatsUI() {
        lblBalance.setText("Тикетов: " + player1.getNumber());
        lblGamesCount.setText("Сыграно раундов: " + player1.getCount());
    }
}
