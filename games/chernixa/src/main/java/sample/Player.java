package sample;
import org.example.casino.BalanceManager;
import org.example.casino.Tiket;
public class Player {
    private String name;
    private Integer count;
    public Player(String name, Integer number) {
        this.name = name;
        count = 0;
    }
    public boolean pay(Integer number) {
        if (BalanceManager.getInstance().spendTickets(Tiket.CHERNYH, number)) {
            this.count++;
            return true;
        } else return false;
    }
    public Integer getCount() {
        return count;
    }
    public Integer getNumber() {
        return BalanceManager.getInstance().getTickets(Tiket.CHERNYH);
    }
    public Integer getMonety() {
        return BalanceManager.getInstance().getCoins();
    }
    public void addNumber(Integer number) {
        BalanceManager.getInstance().addTickets(Tiket.CHERNYH, number);
    }
    public boolean obmenyat(Integer number) {
        return BalanceManager.getInstance().exchangeToTickets(Tiket.CHERNYH, number);
    }
    public boolean obmenyatNazad(Integer number) {
        return BalanceManager.getInstance().exchangeToCoins(Tiket.CHERNYH, number);
    }
    public String getName() {
        return name;
    }
}
