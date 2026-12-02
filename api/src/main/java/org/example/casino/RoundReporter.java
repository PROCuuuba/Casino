package org.example.casino;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

public final class RoundReporter {

    private static final AtomicLong idSource = new AtomicLong();
    private static final List<Consumer<RoundResult>> listeners = new CopyOnWriteArrayList<>();

    private RoundReporter() {
    }

    public static long nextRoundId() {
        return idSource.incrementAndGet();
    }

    public static void report(RoundResult round) {
        Objects.requireNonNull(round, "round");
        for (Consumer<RoundResult> listener : listeners) {
            listener.accept(round);
        }
    }

    public static void addListener(Consumer<RoundResult> listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public static void removeListener(Consumer<RoundResult> listener) {
        listeners.remove(listener);
    }

    static void reset() {
        listeners.clear();
        idSource.set(0);
    }
}
