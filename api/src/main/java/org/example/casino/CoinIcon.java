package org.example.casino;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;

public final class CoinIcon extends Group {
    private static final LinearGradient RIM = new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#fff3b5")), new Stop(0.68, Color.web("#bb6f2d")),
            new Stop(1, Color.web("#f1b561")));
    private static final LinearGradient FACE = new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
            new Stop(0, Color.web("#f5d18a")), new Stop(0.56, Color.web("#e1a251")),
            new Stop(1, Color.web("#f4cb7d")));

    public CoinIcon(double size) {
        double center = size / 2;
        Circle rim = new Circle(center, center, center, RIM);
        Circle face = new Circle(center, center, size * 0.38, FACE);
        face.setStroke(Color.web("#925020"));
        face.setStrokeWidth(size * 0.05);

        double markRadius = size * 0.16;
        Polygon mark = new Polygon(center, center - markRadius, center + markRadius, center,
                center, center + markRadius, center - markRadius, center);
        mark.setFill(Color.web("#874122"));

        getChildren().addAll(rim, face, mark);
        setMouseTransparent(true);
    }
}
