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
import strategy.BonusCoordinator;
import strategy.RoundResult;
import strategy.WinStreakStrategy;

import java.io.InputStream;
import java.util.Objects;

// Главное окно игрового автомата с пиксельным корпусом и выводом результата на центральный экран
public class SlotMachineApp extends Application {
    private static final double MACHINE_WIDTH = 418;
    private static final double MACHINE_HEIGHT = 560;
    private static final String MACHINE_ID = "korentsov";

    private Player player1;
    private ActionChain action = null;
    private BonusCoordinator bonusCoordinator;
    private long roundSequence = 0;

    private ImageView view;
    private Image coinSplashImage;
    private Image slotMachineImage;

    private Label lblBalance;
    private Label lblGamesCount;
    private Label lblHint;
    private Button btnStop;

    private Label lblScreenReels;
    private Label lblScreenResult;
    private Label lblScreenStrategy;
    private Label lblScreenDetails;
    private Label lblScreenBonus;

    // Создает интерфейс автомата, загружает PNG-ресурсы и настраивает обработчики
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Игровой автомат — Цепочка обязанностей");

        player1 = new Player("Николай", 1);
        bonusCoordinator = new BonusCoordinator(new WinStreakStrategy());

        coinSplashImage = loadPngImage("/splash.png");
        slotMachineImage = loadPngImage("/slot_machine.png");

        view = new ImageView(coinSplashImage);
        view.setFitWidth(MACHINE_WIDTH);
        view.setFitHeight(MACHINE_HEIGHT);
        view.setPreserveRatio(true);
        view.setSmooth(false);
        view.setCursor(Cursor.HAND);

        // Обработчик щелчка по изображению игрового автомата
        view.addEventHandler(MouseEvent.MOUSE_CLICKED, event -> {
            if (action == null) return;
            if (!initRound()) return;

            action.process();
            updateStatsUI();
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

        Button btnPay = new Button("Кинуть монетку (+1)");
        btnPay.setStyle("-fx-font-size: 13px; -fx-background-color: #FFD700; -fx-text-fill: #1A1A1A; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 8 12 8 12;");
        btnPay.setCursor(Cursor.HAND);
        btnPay.setOnAction(this::onPay);

        Button btnStart = new Button("Начать игру");
        btnStart.setStyle("-fx-font-size: 13px; -fx-background-color: #43A047; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 8 14 8 14;");
        btnStart.setCursor(Cursor.HAND);
        btnStart.setOnAction(this::onStart);

        btnStop = new Button("Завершить");
        btnStop.setStyle("-fx-font-size: 13px; -fx-background-color: #E53935; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 8 14 8 14;");
        btnStop.setCursor(Cursor.HAND);
        btnStop.setDisable(true);
        btnStop.setOnAction(this::onStop);

        HBox controlsBox = new HBox(12, btnPay, btnStart, btnStop);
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
        updateMachineScreen(
                "[ $ ] [ $ ] [ $ ]",
                "ВСТАВЬТЕ МОНЕТКУ",
                "Автомат готов к игре",
                "Нажмите «Начать игру»",
                "Бонус: Серия побед (0/3)"
        );

        Scene scene = new Scene(root, 520, 710);
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.show();
    }

    // Загружает PNG-изображение из ресурсов приложения
    private Image loadPngImage(String resourcePath) {
        InputStream stream = Objects.requireNonNull(
                getClass().getResourceAsStream(resourcePath),
                "Не найден ресурс изображения: " + resourcePath
        );
        return new Image(stream);
    }

    // Создает стилизованный ретро-экран, расположенный точно поверх экрана на изображении автомата
    private VBox createMachineScreenOverlay() {
        lblScreenReels = new Label();
        lblScreenReels.setFont(Font.font("Consolas", FontWeight.BOLD, 14));
        lblScreenReels.setTextAlignment(TextAlignment.CENTER);
        lblScreenReels.setWrapText(false);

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

        lblScreenBonus = new Label();
        lblScreenBonus.setFont(Font.font("System", FontWeight.BOLD, 10.5));
        lblScreenBonus.setTextFill(Color.web("#FFE082"));
        lblScreenBonus.setTextAlignment(TextAlignment.CENTER);
        lblScreenBonus.setWrapText(false);

        VBox overlay = new VBox(3, lblScreenReels, lblScreenResult, lblScreenStrategy, lblScreenDetails, lblScreenBonus);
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

    // Обрабатывает итог раунда, запрашивает бонус у координатора зала и обновляет экран
    private void onRoundFinished(String reels, String resultTitle, String strategyName,
                                 String details, boolean win, int bet, int prize) {
        roundSequence++;
        RoundResult roundResult = new RoundResult(
                roundSequence,
                MACHINE_ID,
                bet,
                prize,
                win ? RoundResult.Outcome.WIN : RoundResult.Outcome.LOSS
        );

        int bonus = bonusCoordinator.processRound(roundResult);
        String updatedDetails = details;
        String bonusText;

        if (bonus > 0) {
            player1.addNumber(bonus);
            updatedDetails = "Баланс: " + player1.getNumber() + " монет";
            bonusText = "★ БОНУС +" + bonus + " (Серия побед!)";
        } else {
            bonusText = "Серия побед: " + formatStreakProgress();
        }

        updateMachineScreen(reels, resultTitle, strategyName, updatedDetails, bonusText);

        lblHint.setText(player1.getNumber() > 0
                ? "Кликните по автомату для нового спина или «Завершить»."
                : "Монет: 0. Киньте монетку или нажмите «Завершить».");
    }

    private String formatStreakProgress() {
        int streak = bonusCoordinator.getCurrentWinStreak();
        int step = (streak == 0) ? 0 : ((streak % WinStreakStrategy.STREAK_LENGTH == 0)
                ? WinStreakStrategy.STREAK_LENGTH
                : streak % WinStreakStrategy.STREAK_LENGTH);
        return step + "/" + WinStreakStrategy.STREAK_LENGTH;
    }

    // Отображает результат розыгрыша, стратегию и бонус на центральном экране автомата
    private void updateMachineScreen(String reels, String resultTitle, String strategyName,
                                     String details, String bonusText) {
        lblScreenReels.setText(reels);
        lblScreenResult.setText(resultTitle);
        lblScreenStrategy.setText(strategyName);
        lblScreenDetails.setText(details);
        lblScreenBonus.setText(bonusText);

        if (resultTitle.contains("ВЫИГРЫШ")) {
            lblScreenReels.setTextFill(Color.web("#FFD700"));
            lblScreenResult.setTextFill(Color.web("#7CFF6B"));
        } else if (resultTitle.contains("ШАНС")) {
            lblScreenReels.setTextFill(Color.web("#4DD0E1"));
            lblScreenResult.setTextFill(Color.web("#FFD166"));
        } else if (resultTitle.contains("ПРОИГРЫШ") || resultTitle.contains("НЕТ МОНЕТОК")) {
            lblScreenReels.setTextFill(Color.web("#FF6B6B"));
            lblScreenResult.setTextFill(Color.web("#FF8A80"));
        } else {
            lblScreenReels.setTextFill(Color.web("#FFD700"));
            lblScreenResult.setTextFill(Color.web("#E0F2F1"));
        }

        updateStatsUI();
    }

    // Пополняет счет игрока на одну монетку
    public void onPay(ActionEvent actionEvent) {
        player1.addNumber(1);
        updateStatsUI();
        if (action == null) {
            lblHint.setText("Монетка добавлена! Нажмите «Начать игру».");
            updateMachineScreen(
                    "[ $ ] [ $ ] [ $ ]",
                    "МОНЕТА ПРИНЯТА",
                    "Баланс: " + player1.getNumber() + " монет",
                    "Нажмите «Начать игру»",
                    "Серия побед: " + formatStreakProgress()
            );
        } else {
            lblHint.setText("Монетка добавлена! Кликните по автомату для спина.");
        }
    }

    // Запускает игровой режим без списания до первого клика по автомату
    public void onStart(ActionEvent actionEvent) {
        if (player1.getNumber() < 1) {
            lblHint.setText("Нет монет! Нажмите «Кинуть монетку (+1)».");
            updateMachineScreen(
                    "[ ! ] [ ! ] [ ! ]",
                    "НЕТ МОНЕТОК",
                    "Баланс: 0 монет",
                    "Киньте монетку (+1)",
                    "Серия побед: " + formatStreakProgress()
            );
            return;
        }
        view.setImage(slotMachineImage);
        action = new ActionChain(player1, this::onRoundFinished);
        btnStop.setDisable(false);
        lblHint.setText("Кликните по игровому автомату для розыгрыша!");
        updateMachineScreen(
                "[ ? ] [ ? ] [ ? ]",
                "АВТОМАТ ГОТОВ",
                "Ставка: 1 монета за спин",
                "Кликните по автомату!",
                "Серия побед: " + formatStreakProgress()
        );
        updateStatsUI();
    }

    // Завершает игру по желанию пользователя и возвращает заставку автомата
    public void onStop(ActionEvent actionEvent) {
        action = null;
        btnStop.setDisable(true);
        view.setImage(coinSplashImage);
        lblHint.setText("Игра завершена. Нажмите «Начать игру» для нового раунда.");
        updateMachineScreen(
                "[ $ ] [ $ ] [ $ ]",
                "ИГРА ОКОНЧЕНА",
                "Итоговый баланс: " + player1.getNumber(),
                "Нажмите «Начать игру»",
                "Серия побед: " + formatStreakProgress()
        );
        updateStatsUI();
    }

    // Проверяет наличие средств у игрока и списывает 1 монетку за раунд
    public boolean initRound() {
        if (!player1.pay(1)) {
            action = null;
            btnStop.setDisable(true);
            view.setImage(coinSplashImage);
            lblHint.setText("Монеты закончились! Киньте монетку, чтобы продолжить.");
            updateMachineScreen(
                    "[ ! ] [ ! ] [ ! ]",
                    "НЕТ МОНЕТОК",
                    "Баланс: 0 монет",
                    "Киньте монетку (+1)",
                    "Серия побед: " + formatStreakProgress()
            );
            updateStatsUI();
            return false;
        }
        return true;
    }

    // Обновляет показатели баланса и количества раундов на верхней панели
    private void updateStatsUI() {
        lblBalance.setText("Монеток: " + player1.getNumber());
        lblGamesCount.setText("Сыграно раундов: " + player1.getCount());
    }
}
