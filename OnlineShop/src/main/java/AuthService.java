import java.math.BigDecimal;

public class AuthService {
    private final CustomerRepository customers;
    private Customer currentUser;

    public AuthService(CustomerRepository customers) { this.customers = customers; }

    public void register(String username, String password, BigDecimal initialBalance) {
        username = username.trim();
        if (username.isEmpty() || username.length() > 100) throw new CustomException("Логин: от 1 до 100 символов.");
        if (password.isBlank() || password.length() > 200) throw new CustomException("Пароль: от 1 до 200 символов, не только пробелы.");
        BigDecimal balance = Money.valid(initialBalance);
        if (customers.findByUsername(username) != null) throw new CustomException("Этот логин уже занят.");
        customers.add(username, password, balance);
    }

    public Customer login(String username, String password) {
        Customer customer = customers.findByUsername(username.trim());
        if (customer == null || !password.equals(customer.getPassword())) {
            throw new CustomException("Неверный логин или пароль.");
        }
        currentUser = customer;
        return customer;
    }

    public void logout() { currentUser = null; }
    public Customer getCurrentUser() { return currentUser; }
}
