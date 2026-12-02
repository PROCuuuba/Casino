package org.example.casino.hall;

import org.example.casino.HallStrategy;
import java.util.ArrayList;
import java.util.List;
import java.util.ServiceLoader;

public final class StrategyCatalog {
    private StrategyCatalog() {
    }

    public static List<HallStrategy> discover() {
        List<HallStrategy> strategies = new ArrayList<>();
        for (HallStrategy strategy : ServiceLoader.load(HallStrategy.class)) {
            strategies.add(strategy);
        }
        return strategies;
    }
}