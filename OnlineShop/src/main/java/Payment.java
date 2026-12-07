import java.math.BigDecimal;

public class Payment {
    private final BigDecimal amount;
    private boolean paid;

    public Payment(BigDecimal amount) { this.amount = Money.valid(amount); }

    public void processPayment(Customer customer) {
        if (paid) throw new CustomException("Оплата уже выполнена.");
        if (customer.getBalance().compareTo(amount) < 0) {
            throw new CustomException("Недостаточно средств. Нужно: " + amount + ", баланс: " + customer.getBalance());
        }
        customer.setBalance(customer.getBalance().subtract(amount));
        paid = true;
    }
    public boolean isPaid() { return paid; }
    public BigDecimal getAmount() { return amount; }
}
