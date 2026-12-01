package org.example.gamble;

import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import org.example.casino.FxGameMachine;
import org.example.casino.Tiket;

import java.io.IOException;

public final class GambleMachine extends FxGameMachine {
    private final GambleApplication application = new GambleApplication();

    public GambleMachine() {
        super(Tiket.BARKALOV.id, "Три мешочка — Баркалов");
    }

    @Override
    protected void prepare(Stage stage) throws IOException {
        GameSound.setEnabled(true);
        stage.addEventHandler(WindowEvent.WINDOW_HIDDEN, event -> GameSound.close());
        application.prepare(stage);
    }
}
