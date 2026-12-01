package org.example.gamble;
import org.example.casino.BalanceManager;
import org.example.casino.Tiket;
public class Player {
    private final String name;
    private Integer count;
    public Player(String name, Integer number) {
        this.name = name;
        count = 0;
    }
    public boolean pay(Integer number) {
        if (BalanceManager.getInstance().spendTickets(Tiket.BARKALOV, number)) {
            count++;
            return true;
        } else
            return false;
    }
    public String getName() {
        return name;
    }
    public Integer getCount() {
        return count;
    }
    public Integer getNumber() {
        return BalanceManager.getInstance().getTickets(Tiket.BARKALOV);
    }
    public void addNumber(Integer number) {
        BalanceManager.getInstance().addTickets(Tiket.BARKALOV, number);
    }
    public Integer takeNumber() {
        return BalanceManager.getInstance().getTickets(Tiket.BARKALOV);
    }
    public boolean obmenyat(Integer number) {
        return BalanceManager.getInstance().exchangeToTickets(Tiket.BARKALOV, number);
    }
    public boolean obmenyatNazad(Integer number) {
        return BalanceManager.getInstance().exchangeToCoins(Tiket.BARKALOV, number);
    }
}
