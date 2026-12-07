import java.math.BigDecimal;

public class Customer extends User {
    private BigDecimal balance;
    private final String role;

    public Customer(int id, String username, String password, BigDecimal balance, String role) {
        super(id, username, password);
        this.role = role;
        setBalance(balance);
    }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = Money.valid(balance); }
    public boolean isAdmin() { return "ADMIN".equals(role); }

    @Override
    public void printUserInfo() {
        System.out.println((isAdmin() ? "Администратор: " : "Покупатель: ") + getUsername() + " | Баланс: " + balance + " тг.");
    }
}