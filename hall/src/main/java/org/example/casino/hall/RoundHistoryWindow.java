package org.example.casino.hall;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.example.casino.RoundResult;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.function.Function;

final class RoundHistoryWindow {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd.MM HH:mm:ss");
    private final RoundHistory history;
    private Stage stage;
    private TableView<RoundHistory.Entry> table;
    private Label summary;

    RoundHistoryWindow(RoundHistory history) {
        this.history = history;
    }

    void show(Window owner) {
        if (stage == null) create(owner);
        refresh();
        stage.show();
        stage.toFront();
    }

    private void create(Window owner) {
        stage = new Stage();
        stage.initOwner(owner);
        stage.setTitle("История раундов");
        table = new TableView<>();
        table.getStyleClass().add("history-table");
        table.setId("roundHistoryTable");
        table.setPlaceholder(new Label("Завершённых раундов пока нет"));
        table.getColumns().add(column("№", 65, entry -> entry.round().roundId()));
        table.getColumns().add(column("Время", 110, entry -> TIME.format(entry.time())));
        table.getColumns().add(column("Автомат", 220, RoundHistory.Entry::machineTitle));
        table.getColumns().add(column("Ставка, тик.", 100, entry -> entry.round().bet()));
        table.getColumns().add(column("Выплата, тик.", 110, entry -> entry.round().prize()));
        table.getColumns().add(column("Бонус, мон.", 105, RoundHistory.Entry::bonus));
        table.getColumns().add(column("Исход", 100, entry -> outcome(entry.round())));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        summary = new Label();
        summary.setId("roundHistorySummary");
        summary.setWrapText(true);
        summary.getStyleClass().add("history-summary");
        Label title = new Label("История раундов");
        title.getStyleClass().add("hall-title");
        Label subtitle = new Label("Результаты игр текущего сеанса");
        subtitle.getStyleClass().add("hall-subtitle");
        VBox header = new VBox(4, title, subtitle);
        header.getStyleClass().add("header");
        header.setPadding(new Insets(18, 22, 16, 22));
        Label hint = new Label("История текущего сеанса. Ставки и выплаты — в тикетах, бонусы — в монетах.");
        hint.setWrapText(true);
        hint.getStyleClass().add("section-hint");
        Button close = new Button("Закрыть");
        close.getStyleClass().add("coin-button");
        close.setPrefWidth(110);
        close.setOnAction(event -> stage.close());
        HBox footer = new HBox(close);
        footer.setAlignment(Pos.CENTER_RIGHT);
        VBox bottom = new VBox(12, summary, footer);
        bottom.getStyleClass().add("status-bar");
        bottom.setPadding(new Insets(14, 22, 16, 22));
        VBox content = new VBox(12, hint, table);
        content.setPadding(new Insets(16, 22, 18, 22));
        VBox.setVgrow(table, javafx.scene.layout.Priority.ALWAYS);
        BorderPane root = new BorderPane();
        root.setTop(header);
        root.setCenter(content);
        root.setBottom(bottom);
        Scene scene = new Scene(root, 920, 520);
        scene.getStylesheets().add(HelloApplication.class.getResource("hall.css").toExternalForm());
        stage.setScene(scene);
        stage.setMinWidth(800);
        stage.setMinHeight(420);
    }

    void refresh() {
        if (stage == null) return;
        var rows = new ArrayList<>(history.entries());
        Collections.reverse(rows);
        table.getItems().setAll(rows);
        table.sort();
        RoundHistory.Totals totals = history.totals();
        summary.setText("Раундов: " + totals.rounds() + "   ·   Ставки: " + totals.bets()
                + " тик.   ·   Выплаты: " + totals.prizes() + " тик.   ·   Бонусы: " + totals.bonuses() + " мон.");
    }

    void close() {
        if (stage != null) stage.close();
    }

    private static String outcome(RoundResult round) {
        if (round.outcome() == RoundResult.Outcome.WIN) return "Выигрыш";
        if (round.outcome() == RoundResult.Outcome.LOSS) return "Проигрыш";
        return "Не указан";
    }

    private static <T> TableColumn<RoundHistory.Entry, T> column(String title, double width,
                                                               Function<RoundHistory.Entry, T> value) {
        TableColumn<RoundHistory.Entry, T> column = new TableColumn<>(title);
        column.setPrefWidth(width);
        column.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(value.apply(cell.getValue())));
        return column;
    }
}
