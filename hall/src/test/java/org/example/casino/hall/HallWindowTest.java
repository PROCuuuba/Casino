package org.example.casino.hall;
import javafx.application.Platform;
import javafx.animation.PauseTransition;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.TableView;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.FlowPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.stage.WindowEvent;
import javafx.util.Duration;
import org.example.casino.BalanceManager;
import org.example.casino.CoinIcon;
import org.example.casino.GameMachine;
import org.example.casino.Tiket;
import org.example.casino.RoundReporter;
import org.example.casino.RoundResult;
import org.example.casino.HallStrategy;
import org.example.casino.hall.strategies.HallStrategies;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
@EnabledIfSystemProperty(named = "casino.gui.tests", matches = "true")
class HallWindowTest {
    record Play(String id, String pay, String funded, String start, String started) {}
    static Stream<Play> bagGames() {
        return Stream.of(
                new Play("barkalov.gamble", "Монета → тикет", "Тикет получен. Нажмите «Начать игру».", "Начать игру", "Выберите один из трёх мешочков."),
                new Play("chernixa.ludka", "Монета → тикет", "Тикетов: 1", "Старт игры", "Игра идет..."),
                new Play("korentsov.pixel", "Монета → тикет", "Тикетов: 1", "Начать игру", "Сыграно раундов: 1"),
                new Play("varganov.bags", "Монета → тикет", "Тикеты: 1 | Сыграно попыток: 0", "Начать игру", "Выберите любой сундук.")
        );
    }
    @BeforeAll
    static void startFx() {
        Platform.startup(() -> Platform.setImplicitExit(false));
    }
    @AfterAll
    static void stopFx() {
        Platform.exit();
    }
    @BeforeEach
    void resetBalance() throws Exception {
        var reset = new FutureTask<Void>(() -> {
            BalanceManager balance = BalanceManager.getInstance();
            if (balance.getCoins() > 0) balance.spendCoins(balance.getCoins());
            for (Tiket tiket : Tiket.values()) {
                if (balance.getTickets(tiket) > 0) balance.spendTickets(tiket, balance.getTickets(tiket));
            }
            return null;
        });
        Platform.runLater(reset);
        reset.get(5, TimeUnit.SECONDS);
    }
    @Test
    void alignsPlayButtonsAndHidesEmptyStatus() throws Exception {
        withHall(hall -> {
            Parent root = hall.getScene().getRoot();
            root.applyCss();
            root.layout();
            Label balance = (Label) root.lookup("#balance");
            assertEquals("0", balance.getText());
            assertInstanceOf(CoinIcon.class, balance.getGraphic());
            FlowPane cards = (FlowPane) root.lookup("#cards");
            double previousCardX = Double.POSITIVE_INFINITY;
            double rowButtonY = 0;
            for (var card : cards.getChildren()) {
                Button play = button((Parent) card, "Играть");
                double buttonY = play.localToScene(play.getLayoutBounds()).getMaxY();
                if (card.getLayoutX() <= previousCardX) rowButtonY = buttonY;
                assertEquals(rowButtonY, buttonY, 0.1);
                previousCardX = card.getLayoutX();
            }
            Label status = (Label) root.lookup("#status");
            assertFalse(status.isVisible());
            assertFalse(status.isManaged());
            button(root, "Добавить 5 монет").fire();
            assertTrue(status.isVisible());
            assertTrue(status.getText().contains("добавлено 5 монет"));
        });
    }
    @ParameterizedTest(name = "{0}")
    @MethodSource("bagGames")
    void startsTheSelectedGameAndReturnsViaItsButton(Play scenario) throws Exception {
        withHall(hall -> {
            play(hall, scenario.id(), game -> {
                Parent root = game.getScene().getRoot();
                BalanceManager.getInstance().addCoins(1); // монетка из зала, ее меняем на тикет
                button(root, scenario.pay()).fire();
                assertTrue(labels(root).contains(scenario.funded()), labels(root).toString());
                button(root, "Тикет в монетку").fire();
                assertEquals(1, BalanceManager.getInstance().getCoins());
                button(root, scenario.pay()).fire();
                button(root, scenario.start()).fire();
                assertTrue(labels(root).contains(scenario.started()), labels(root).toString());
                button(root, "В каталог").fire();
            });
        });
    }
    @Test
    void aFailedLaunchDoesNotPreventPlayingOtherGamesInTheSameHall() throws Exception {
        withHall(hall -> {
            select(hall, "test.probe");
            button(hall.getScene().getRoot(), "Открыть автомат").fire();
            assertTrue(status(hall).contains("Имитированный отказ запуска"), status(hall));
            assertEquals(List.of(hall), List.copyOf(Window.getWindows()));
            play(hall, "varganov.bags", game -> {
                game.fireEvent(new WindowEvent(game, WindowEvent.WINDOW_CLOSE_REQUEST));
            });
            play(hall, "barkalov.gamble", game -> button(game.getScene().getRoot(), "В каталог").fire());
        });
    }
    @Test
    void finishesAPaidRoundBeforeOpeningAnotherMachine() throws Exception {
        withHall(hall -> {
            BalanceManager balance = BalanceManager.getInstance();
            balance.addCoins(125);
            balance.exchangeToTickets(Tiket.PUTILIN, 100); // в зале останется 25 монет
            CompletableFuture<Void> completed = new CompletableFuture<>();
            int[] settled = new int[1];
            select(hall, "putilin.pouches");
            Parent card = (Parent) hall.getScene().lookup(".putilin-pouches");
            assertTrue(labels(card).contains("Рулетка"));
            assertTrue(labels(card).contains("Ставки на цвет: красный и чёрный ×2, зелёный ×5"));
            play(hall, "putilin.pouches", game -> {
                Parent root = game.getScene().getRoot();
                ((TextField) root.lookup("#betAmount")).setText("25");
                root.lookupAll(".toggle-button").stream().map(ToggleButton.class::cast)
                        .filter(toggle -> toggle.getText().equals("Зелёный ×5")).findFirst().orElseThrow().fire();
                button(root, "Крутить").fire();
                settled[0] = balance.getTickets(Tiket.PUTILIN);
                assertTrue(settled[0] == 75 || settled[0] == 200);
                PauseTransition wait = new PauseTransition(Duration.seconds(3.5));
                wait.setOnFinished(event -> {
                    try {
                        assertTrue(((Label) root.lookup("#rouletteStatus")).getText().startsWith("Выпал "));
                        assertEquals("Тикеты: " + settled[0], ((Label) root.lookup("#rouletteBalance")).getText());
                        assertEquals(settled[0], balance.getTickets(Tiket.PUTILIN));
                        completed.complete(null);
                    } catch (Throwable failure) {
                        completed.completeExceptionally(failure);
                    } finally {
                        button(root, "В каталог").fire();
                    }
                });
                wait.play();
            });
            completed.get(2, TimeUnit.SECONDS);
            assertEquals("25", ((Label) hall.getScene().lookup("#balance")).getText());
            play(hall, "barkalov.gamble", game -> {
                Parent root = game.getScene().getRoot();
                button(root, "Монета → тикет").fire();
                assertEquals(24, balance.getCoins());
                assertEquals(1, balance.getTickets(Tiket.BARKALOV));
                button(root, "Начать игру").fire();
                assertEquals(0, balance.getTickets(Tiket.BARKALOV));
                button(root, "В каталог").fire();
            });
            assertEquals(24, balance.getCoins());
            button(hall.getScene().getRoot(), "История раундов").fire();
            Stage history = historyWindow();
            var table = historyTable(history);
            assertEquals(1, table.getItems().size());
            RoundResult recorded = table.getItems().getFirst().round();
            assertEquals("putilin.pouches", recorded.machineId());
            assertEquals(25, recorded.bet());
            assertEquals(settled[0] - 75, recorded.prize());
            history.close();
        });
    }
    @Test
    void playsThreeInRowAndLottoWithSharedBalance() throws Exception {
        withHall(hall -> {
            BalanceManager balance = BalanceManager.getInstance();
            balance.addCoins(10);
            play(hall, "larin.threerows", game -> {
                Parent root = game.getScene().getRoot();
                assertTrue(labels(root).contains("Тикетов: 0"));
                var topUp = button(root, "Монета → тикет");
                assertTrue(topUp.isVisible());
                topUp.fire();
                assertEquals(9, balance.getCoins());
                assertEquals(1, balance.getTickets(Tiket.LARIN));
                assertTrue(labels(root).contains("Тикетов: 1"), labels(root).toString());
                button(root, "Тикет в монетку").fire();
                assertEquals(10, balance.getCoins());
                assertEquals(0, balance.getTickets(Tiket.LARIN));
                topUp.fire();
                assertTrue(labels(root).contains("Вращений: 0"));
                button(root, "Вращение (1 тикет)").fire();
                assertTrue(labels(root).contains("Вращений: 1"), labels(root).toString());
                button(root, "В каталог").fire();
            });
            play(hall, "barkalov.lotto536", game -> {
                Parent root = game.getScene().getRoot();
                Button topUp = button(root, "Монета → тикет");
                assertTrue(topUp.isVisible());
                assertTrue(topUp.isManaged());
                topUp.fire();
                topUp.fire();
                assertEquals(7, balance.getCoins());
                assertEquals(2, balance.getTickets(Tiket.MOGILEVTSEV));
                button(root, "Тикет в монетку").fire();
                assertEquals(8, balance.getCoins());
                topUp.fire();
                assertEquals("2", ((Label) root.lookup("#balanceValue")).getText());
                ((Button) root.lookup("#randomButton")).fire();
                ((Button) root.lookup("#drawButton")).fire();
                assertEquals(0, balance.getTickets(Tiket.MOGILEVTSEV));
                button(root, "В каталог").fire();
            });
            assertEquals(7, balance.getCoins());
        });
    }
    @Test
    void playsOrbitaAndCarriesItsBalanceIntoAnotherGame() throws Exception {
        withHall(hall -> {
            BalanceManager balance = BalanceManager.getInstance();
            balance.addCoins(1);
            play(hall, "barkalov.orbita", game -> {
                Parent root = game.getScene().getRoot();
                Button spin = (Button) root.lookup("#orbitaSpin");
                Label displayedBalance = (Label) root.lookup("#orbitaBalance");
                assertEquals("0", displayedBalance.getText());
                assertTrue(spin.isDisabled());
                button(root, "Монета → тикет").fire();
                assertEquals(1, balance.getTickets(Tiket.ORBITA));
                assertEquals(0, balance.getCoins());
                button(root, "Тикет в монетку").fire();
                assertEquals(1, balance.getCoins());
                assertTrue(spin.isDisabled());
                button(root, "Монета → тикет").fire();
                assertFalse(spin.isDisabled());
                spin.fire();
                long distinctSymbols = Stream.of("#orbitaReel1", "#orbitaReel2", "#orbitaReel3")
                        .map(id -> ((Label) root.lookup(id)).getText())
                        .distinct()
                        .count();
                int payout = switch ((int) distinctSymbols) {
                    case 1 -> 6;
                    case 2 -> 1;
                    default -> 0;
                };
                assertEquals(payout, balance.getTickets(Tiket.ORBITA));
                assertEquals(Integer.toString(payout), displayedBalance.getText());
                button(root, "В каталог").fire();
            });
            play(hall, "larin.threerows", game -> {
                Parent root = game.getScene().getRoot();
                assertEquals(Integer.toString(balance.getCoins()), ((Label) hall.getScene().lookup("#balance")).getText());
                assertTrue(labels(root).contains("Тикетов: " + balance.getTickets(Tiket.LARIN)));
                button(root, "В каталог").fire();
            });
        });
    }
    @Test
    void historyShowsAllGamesOnceAndSurvivesReopening() throws Exception {
        withHall(hall -> {
            Parent root = hall.getScene().getRoot();
            button(root, "История раундов").fire();
            Stage window = historyWindow();
            TableView<RoundHistory.Entry> table = historyTable(window);
            assertTrue(table.getItems().isEmpty());
            var games = GameCatalog.discover().machines().stream()
                    .filter(game -> !game.id().equals("test.probe")).toList();
            RoundResult last = null;
            int coins = BalanceManager.getInstance().getCoins();
            for (GameMachine game : games) {
                last = new RoundResult(RoundReporter.nextRoundId(), game.id(), 1, 0, RoundResult.Outcome.LOSS);
                RoundReporter.report(last);
            }
            RoundReporter.report(last);
            assertEquals(games.size(), table.getItems().size());
            assertEquals(last, table.getItems().getFirst().round());
            assertEquals(games.stream().map(GameMachine::title).collect(java.util.stream.Collectors.toSet()),
                    table.getItems().stream().map(RoundHistory.Entry::machineTitle).collect(java.util.stream.Collectors.toSet()));
            assertEquals(coins, BalanceManager.getInstance().getCoins());
            button(window.getScene().getRoot(), "Закрыть").fire();
            RoundReporter.report(new RoundResult(RoundReporter.nextRoundId(), games.getFirst().id(), 0, 0,
                    RoundResult.Outcome.LOSS));
            button(root, "История раундов").fire();
            assertEquals(window, historyWindow());
            assertEquals(games.size() + 1, table.getItems().size());
            assertTrue(((Label) window.getScene().lookup("#roundHistorySummary")).getText()
                    .contains("Раундов: " + (games.size() + 1)));
            window.close();
        });
    }

    @Test
    void historyDisplaysBonusWithoutCreditingItAgain() throws Exception {
        withHall(hall -> {
            @SuppressWarnings("unchecked")
            ComboBox<HallStrategy> strategies = (ComboBox<HallStrategy>) hall.getScene().lookup("#strategyBox");
            strategies.getSelectionModel().select(strategies.getItems().stream()
                    .filter(strategy -> strategy instanceof HallStrategies.FirstSuccessStrategy).findFirst().orElseThrow());
            RoundResult round = new RoundResult(RoundReporter.nextRoundId(), "putilin.pouches", 10, 20, RoundResult.Outcome.WIN);
            RoundReporter.report(round);
            assertEquals(3, BalanceManager.getInstance().getCoins());
            button(hall.getScene().getRoot(), "История раундов").fire();
            Stage window = historyWindow();
            var entry = historyTable(window).getItems().getFirst();
            assertEquals(round, entry.round());
            assertEquals("Рулетка", entry.machineTitle());
            assertEquals(3, entry.bonus());
            RoundReporter.report(round);
            assertEquals(1, historyTable(window).getItems().size());
            window.close();
            button(hall.getScene().getRoot(), "История раундов").fire();
            assertEquals(3, BalanceManager.getInstance().getCoins());
            assertTrue(((Label) historyWindow().getScene().lookup("#roundHistorySummary")).getText().contains("Бонусы: 3 мон."));
            historyWindow().close();
        });
    }

    @Test
    void closingHallClosesHistoryAndUnsubscribesFromNewRounds() throws Exception {
        withHall(hall -> {
            @SuppressWarnings("unchecked")
            ComboBox<HallStrategy> strategies = (ComboBox<HallStrategy>) hall.getScene().lookup("#strategyBox");
            strategies.getSelectionModel().select(strategies.getItems().stream()
                    .filter(strategy -> strategy instanceof HallStrategies.FirstSuccessStrategy).findFirst().orElseThrow());
            button(hall.getScene().getRoot(), "История раундов").fire();
            Stage window = historyWindow();
            hall.close();
            assertFalse(window.isShowing());
            RoundReporter.report(new RoundResult(RoundReporter.nextRoundId(), "putilin.pouches", 1, 2, RoundResult.Outcome.WIN));
            assertEquals(0, BalanceManager.getInstance().getCoins());
            assertTrue(historyTable(window).getItems().isEmpty());
        });
    }

    private static Stage historyWindow() {
        return Window.getWindows().stream().filter(Stage.class::isInstance).map(Stage.class::cast)
                .filter(stage -> "История раундов".equals(stage.getTitle())).findFirst().orElseThrow();
    }

    @SuppressWarnings("unchecked")
    private static TableView<RoundHistory.Entry> historyTable(Stage stage) {
        return (TableView<RoundHistory.Entry>) stage.getScene().lookup("#roundHistoryTable");
    }

    private static GameMachine select(Stage hall, String id) {
        @SuppressWarnings("unchecked")
        var list = (ListView<GameMachine>) hall.getScene().lookup("#machines");
        var machine = list.getItems().stream().filter(item -> item.id().equals(id)).findFirst().orElseThrow();
        list.getSelectionModel().select(machine);
        return machine;
    }
    private static void play(Stage hall, String id, WindowCheck action) throws Exception {
        GameMachine machine = select(hall, id);
        var interaction = new FutureTask<Void>(() -> {
            try {
                var game = Window.getWindows().stream().filter(window -> window != hall)
                        .map(Stage.class::cast).findFirst().orElseThrow();
                assertEquals(machine.title(), game.getTitle());
                assertEquals(Modality.APPLICATION_MODAL, game.getModality());
                assertSame(game.getScene().getRoot(), game.getScene().getFocusOwner());
                action.run(game);
                return null;
            } catch (Exception | AssertionError failure) {
                List.copyOf(Window.getWindows()).stream().filter(window -> window != hall).forEach(Window::hide);
                throw failure;
            }
        });
        Platform.runLater(interaction);
        button(hall.getScene().getRoot(), "Открыть автомат").fire();
        assertTrue(interaction.isDone(), () -> "Игра не запустилась: " + status(hall));
        interaction.get(2, TimeUnit.SECONDS);
        assertEquals(List.of(hall), List.copyOf(Window.getWindows()));
        assertTrue(status(hall).contains("вернулись в каталог"));
    }
    private static Button button(Parent root, String text) {
        return root.lookupAll(".button").stream().filter(Button.class::isInstance).map(Button.class::cast)
                .filter(button -> text.equals(button.getText()) && !button.isDisabled()).findFirst().orElseThrow();
    }
    private static List<String> labels(Parent root) {
        return root.lookupAll(".label").stream().map(Label.class::cast).map(Label::getText).toList();
    }
    private static String status(Stage hall) {
        return ((Label) hall.getScene().lookup("#status")).getText();
    }
    @FunctionalInterface
    interface WindowCheck {
        void run(Stage stage) throws Exception;
    }
    private static void withHall(WindowCheck check) throws Exception {
        var task = new FutureTask<Void>(() -> {
            Stage hall = new Stage();
            try {
                new HelloApplication().start(hall);
                check.run(hall);
                return null;
            } finally {
                hall.close();
            }
        });
        Platform.runLater(task);
        task.get(20, TimeUnit.SECONDS);
    }
}
