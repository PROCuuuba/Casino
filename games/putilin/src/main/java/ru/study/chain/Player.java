package ru.study.chain;
import org.example.casino.BalanceManager;
import org.example.casino.Tiket;
public final class Player {
    private final BalanceManager balance = BalanceManager.getInstance();
    public int getBalance() { return balance.getTickets(Tiket.PUTILIN); }
    // сюда приходит выигрыш, он тоже в тикетах
    public void addCoins(long amount) {
        if (amount < 0) throw new IllegalArgumentException("Количество монет не может быть отрицательным.");
        if (amount > 0) balance.addTickets(Tiket.PUTILIN, Math.toIntExact(amount));
    }
    public boolean obmenyat(int amount) {
        return balance.exchangeToTickets(Tiket.PUTILIN, amount);
    }
    public boolean obmenyatNazad(int amount) {
        return balance.exchangeToCoins(Tiket.PUTILIN, amount);
    }
    public void pay(int bet) {
        if (bet <= 0) throw new IllegalArgumentException("Ставка должна быть положительной.");
        if (!balance.spendTickets(Tiket.PUTILIN, bet)) throw new IllegalArgumentException("Недостаточно тикетов для ставки.");
    }
}
