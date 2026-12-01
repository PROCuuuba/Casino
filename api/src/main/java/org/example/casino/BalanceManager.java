package org.example.casino;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.IntConsumer;
public final class BalanceManager {
    private static final BalanceManager instance = new BalanceManager();
    private final List<IntConsumer> listeners = new CopyOnWriteArrayList<>();
    private int coins;
    // тикеты каждого автомата лежат отдельно
    private final Map<Tiket, Integer> tikety = new EnumMap<>(Tiket.class);
    private BalanceManager() {
    }
    public static BalanceManager getInstance() {
        return instance;
    }
    public synchronized int getCoins() {
        return coins;
    }
    public synchronized void addCoins(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Количество монет должно быть положительным");
        }
        coins += amount;
        notifyListeners();
    }
    public synchronized boolean spendCoins(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Ставка должна быть положительной");
        }
        if (coins < amount) {
            return false;
        }
        coins -= amount;
        notifyListeners();
        return true;
    }
    public synchronized int getTickets(Tiket tiket) {
        return tikety.getOrDefault(tiket, 0);
    }
    // достаток игрока: монеты плюс тикеты всех автоматов (для бонусных стратегий зала)
    public synchronized int playerWealth() {
        int total = coins;
        for (int amount : tikety.values()) {
            total += amount;
        }
        return total;
    }
    public synchronized void addTickets(Tiket tiket, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Количество тикетов должно быть положительным");
        }
        tikety.put(tiket, getTickets(tiket) + amount);
        notifyListeners();
    }
    public synchronized boolean spendTickets(Tiket tiket, int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Количество тикетов должно быть положительным");
        }
        if (getTickets(tiket) < amount) {
            return false;
        }
        tikety.put(tiket, getTickets(tiket) - amount);
        notifyListeners();
        return true;
    }
    // монеты -> тикеты автомата (1 к 1)
    public synchronized boolean exchangeToTickets(Tiket tiket, int amount) {
        if (!spendCoins(amount)) {
            return false;
        }
        addTickets(tiket, amount);
        return true;
    }
    // тикеты автомата -> монеты (1 к 1)
    public synchronized boolean exchangeToCoins(Tiket tiket, int amount) {
        if (!spendTickets(tiket, amount)) {
            return false;
        }
        addCoins(amount);
        return true;
    }
    public void addListener(IntConsumer listener) {
        listeners.add(listener);
        listener.accept(getCoins());
    }
    public void removeListener(IntConsumer listener) {
        listeners.remove(listener);
    }
    private void notifyListeners() {
        int currentCoins = coins;
        for (IntConsumer listener : listeners) {
            listener.accept(currentCoins);
        }
    }
}
