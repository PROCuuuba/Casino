package com.example.chain;
import org.example.casino.BalanceManager;
import org.example.casino.Tiket;
public class Player {
    private final String name;
    private int gamesCount;
    public Player(String name, int coins) {
        this.name = name;
    }
    public boolean payForGame() {
        if (!BalanceManager.getInstance().spendTickets(Tiket.VARGANOV, 1)) return false;
        gamesCount++;
        return true;
    }
    // сюда приходит выигрыш, он тоже в тикетах
    public void addCoins(int count) {
        BalanceManager.getInstance().addTickets(Tiket.VARGANOV, count);
    }
    public boolean obmenyat(int count) {
        return BalanceManager.getInstance().exchangeToTickets(Tiket.VARGANOV, count);
    }
    public boolean obmenyatNazad(int count) {
        return BalanceManager.getInstance().exchangeToCoins(Tiket.VARGANOV, count);
    }
    public String getName() {
        return name;
    }
    public int getCoins() {
        return BalanceManager.getInstance().getTickets(Tiket.VARGANOV);
    }
    public int getGamesCount() {
        return gamesCount;
    }
}
