package model;
import org.example.casino.BalanceManager;
import org.example.casino.Tiket;
public class Player {
    private String name;
    private Integer count;
    public Player(String name, Integer number) {
        this.name = name;
        this.count = 0;
    }
    public boolean pay(Integer cost) {
        if (BalanceManager.getInstance().spendTickets(Tiket.KORENTSOV, cost)) {
            this.count++;
            return true;
        }
        return false;
    }
    public Integer getCount() {
        return count;
    }
    public Integer getNumber() {
        return BalanceManager.getInstance().getTickets(Tiket.KORENTSOV);
    }
    public void addNumber(Integer coins) {
        BalanceManager.getInstance().addTickets(Tiket.KORENTSOV, coins);
    }
    public boolean obmenyat(Integer coins) {
        return BalanceManager.getInstance().exchangeToTickets(Tiket.KORENTSOV, coins);
    }
    public boolean obmenyatNazad(Integer coins) {
        return BalanceManager.getInstance().exchangeToCoins(Tiket.KORENTSOV, coins);
    }
    public String getName() {
        return name;
    }
}
