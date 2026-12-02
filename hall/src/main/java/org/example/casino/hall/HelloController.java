package org.example.casino.hall;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.example.casino.BalanceManager;
import org.example.casino.ButtonSound;
import org.example.casino.CoinIcon;
import org.example.casino.GameMachine;
import org.example.casino.HallStrategy;
import org.example.casino.RoundResult;

import java.util.HashSet;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;
import java.util.stream.Collectors;

public class HelloController {
    private final GameCatalog catalog;
    private final BalanceManager balanceManager = BalanceManager.getInstance();
    private final BackgroundMusic music = new BackgroundMusic();
    private final BonusCoordinator bonusCoordinator = new BonusCoordinator(StrategyCatalog.discover().getFirst());
    private final RoundHistory history;
    private final RoundHistoryWindow historyWindow;
    private final BiConsumer<RoundResult, Integer> historyListener = this::recordRound;
    private final IntConsumer balanceListener = this::refreshBalance;

    // Трекер нажатых клавиш для секретной комбинации K+J+L
    private final Set<KeyCode> pressedKeys = new HashSet<>();

    private boolean closed;

    @FXML private ListView<GameMachine> machines;
    @FXML private FlowPane cards;
    @FXML private Button playButton;
    @FXML private Button musicButton;
    @FXML private ComboBox<HallStrategy> strategyBox;
    @FXML private Label status;
    @FXML private Label balance;
    @FXML private VBox strategyPanel; // Скрытая панель стратегий из FXML

    public HelloController() {
        this(GameCatalog.discover());
    }

    HelloController(GameCatalog catalog) {
        this.catalog = catalog;
        history = new RoundHistory(catalog.machines().stream()
                .collect(Collectors.toMap(GameMachine::id, GameMachine::title)));
        historyWindow = new RoundHistoryWindow(history);
    }

    @FXML
    private void initialize() {
        machines.getItems().setAll(catalog.machines());
        machines.setPlaceholder(new Label("Нет подключённых автоматов"));
        machines.setCellFactory(view -> new ListCell<>() {
            @Override
            protected void updateItem(GameMachine machine, boolean empty) {
                super.updateItem(machine, empty);
                setText(empty || machine == null ? null : machine.title());
            }
        });
        playButton.disableProperty().bind(machines.getSelectionModel().selectedItemProperty().isNull());
        machines.getSelectionModel().selectedItemProperty().addListener((value, oldMachine, newMachine) -> refreshCards());
        machines.getSelectionModel().selectFirst();
        refreshCards();
        status.visibleProperty().bind(status.textProperty().isNotEmpty());
        status.managedProperty().bind(status.visibleProperty());

        // --- НАСТРОЙКА СТРАТЕГИЙ (динамическое обнаружение через ServiceLoader) ---
        strategyBox.getItems().setAll(StrategyCatalog.discover());
        strategyBox.setValue(bonusCoordinator.getStrategy());
        strategyBox.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(HallStrategy strategy) {
                return strategy == null ? null : strategy.getName();
            }
            @Override
            public HallStrategy fromString(String name) {
                return strategyBox.getItems().stream()
                        .filter(strategy -> strategy.getName().equals(name))
                        .findFirst().orElse(null);
            }
        });
        strategyBox.valueProperty().addListener((value, oldStrategy, newStrategy) -> {
            if (newStrategy != null) {
                bonusCoordinator.setStrategy(newStrategy);
                status.setText("Стратегия бонусов: «" + newStrategy.getName() + "». Применяется со следующего раунда.");
            }
        });

        bonusCoordinator.addBonusListener((round, bonus) -> Platform.runLater(() -> status.setText(
                "Бонус по стратегии «" + bonusCoordinator.getStrategy().getName() + "»: +" + bonus
                        + " монет за раунд на автомате «" + history.machineTitle(round.machineId()) + "».")));
        bonusCoordinator.addRoundListener(historyListener);
        balance.setGraphic(new CoinIcon(22));
        balanceManager.addListener(balanceListener);
        balance.setText(Integer.toString(balanceManager.getCoins()));
        music.start();

        // --- СЕКРЕТНАЯ КОМБИНАЦИЯ K + J + L ---
        // Сцена ещё не прикреплена во время initialize(), поэтому ждём её появления
        machines.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                installSecretCombinationFilter(newScene);
            }
        });
    }

    private void installSecretCombinationFilter(javafx.scene.Scene scene) {
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            pressedKeys.add(event.getCode());
            if (pressedKeys.containsAll(Set.of(KeyCode.K, KeyCode.J, KeyCode.L))) {
                toggleStrategyPanel();
                pressedKeys.removeAll(Set.of(KeyCode.K, KeyCode.J, KeyCode.L));
            }
        });
        scene.addEventFilter(KeyEvent.KEY_RELEASED, event -> {
            pressedKeys.remove(event.getCode());
        });
    }

    private void toggleStrategyPanel() {
        boolean isCurrentlyVisible = strategyPanel.isVisible();
        strategyPanel.setVisible(!isCurrentlyVisible);
        strategyPanel.setManaged(!isCurrentlyVisible);

        if (!isCurrentlyVisible) {
            status.setText("Режим администратора зала активирован.");
        } else {
            status.setText("Режим администратора зала скрыт.");
        }
    }

    @FXML
    private void openHistory() {
        historyWindow.show(machines.getScene().getWindow());
    }

    private void recordRound(RoundResult round, int bonus) {
        history.add(round, bonus);
        if (Platform.isFxApplicationThread()) historyWindow.refresh();
        else Platform.runLater(() -> {
            if (!closed) historyWindow.refresh();
        });
    }

    private void refreshBalance(int coins) {
        Platform.runLater(() -> {
            if (!closed) balance.setText(Integer.toString(coins));
        });
    }

    void close() {
        closed = true;
        historyWindow.close();
        bonusCoordinator.removeRoundListener(historyListener);
        bonusCoordinator.close();
        balanceManager.removeListener(balanceListener);
        music.close();
    }

    @FXML
    private void openSelected() {
        GameMachine machine = machines.getSelectionModel().getSelectedItem();
        if (machine == null) return;
        try {
            ButtonSound.stop();
            machine.open();
            status.setText("Вы вернулись в каталог. Можно выбрать другой автомат.");
        } catch (RuntimeException | LinkageError failure) {
            Throwable cause = failure.getCause() == null ? failure : failure.getCause();
            String detail = cause.getMessage() == null ? cause.getClass().getSimpleName() : cause.getMessage();
            status.setText("Не удалось открыть «" + machine.title() + "»: " + detail);
        }
    }

    @FXML
    private void addCoins() {
        balanceManager.addCoins(5);
        status.setText("В общий баланс добавлено 5 монет.");
    }

    @FXML
    private void toggleMusic() {
        boolean playing = music.toggle();
        musicButton.setText(playing ? "♫ Музыка" : "♫ Без звука");
    }

    private void refreshCards() {
        if (cards == null) return;
        cards.getChildren().clear();
        for (GameMachine machine : catalog.machines()) cards.getChildren().add(createCard(machine));
    }

    private VBox createCard(GameMachine machine) {
        Label icon = new Label(icon(machine));
        icon.getStyleClass().add("card-icon");
        Label title = new Label(machine.title());
        title.getStyleClass().add("card-title");
        title.setWrapText(true);
        Label detail = new Label(description(machine));
        detail.getStyleClass().add("card-detail");
        detail.setWrapText(true);
        Button open = new Button("Играть");
        open.getStyleClass().add("card-button");
        open.setOnAction(event -> {
            machines.getSelectionModel().select(machine);
            openSelected();
        });
        VBox content = new VBox(9, icon, title, detail);
        content.setAlignment(Pos.TOP_CENTER);
        VBox.setVgrow(content, Priority.ALWAYS);
        VBox card = new VBox(9, content, open);
        card.setAlignment(Pos.CENTER);
        card.getStyleClass().add("game-card");
        card.getStyleClass().add(machine.id().replace('.', '-'));
        if (machine == machines.getSelectionModel().getSelectedItem()) card.getStyleClass().add("selected-card");
        card.setOnMouseClicked(event -> machines.getSelectionModel().select(machine));
        return card;
    }

    private String description(GameMachine machine) {
        return switch (machine.id()) {
            case "barkalov.gamble" -> "Испытайте удачу и выберите мешочек";
            case "chernixa.ludka" -> "Потрясите магический шар и испытайте удачу";
            case "larin.threerows" -> "Соберите три одинаковых символа в ряд";
            case "putilin.pouches" -> "Ставки на цвет: красный и чёрный ×2, зелёный ×5";
            case "varganov.bags" -> "Откройте сундук и найдите награду";
            case "korentsov.pixel" -> "Пиксельный автомат с собственным стилем";
            case "barkalov.lotto536" -> "Лотерея 5 из 36: выберите 5 чисел и выиграйте приз";
            default -> "Игровой автомат участника команды";
        };
    }

    private String icon(GameMachine machine) {
        return switch (machine.id()) {
            case "barkalov.gamble" -> "♠";
            case "chernixa.ludka" -> "♦";
            case "korentsov.pixel" -> "▣";
            case "larin.threerows" -> "777";
            case "barkalov.lotto536" -> "5/36";
            case "putilin.pouches" -> "★";
            case "varganov.bags" -> "▰";
            default -> "?";
        };
    }
}
