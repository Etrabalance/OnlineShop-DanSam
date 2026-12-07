import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

// Запускать только на ОТДЕЛЬНОЙ пустой тестовой базе. Команды — в checks/README.txt.
public class IntegrationCheck {
    private static int checks;
    private static DBConnection database;

    public static void main(String[] args) throws Exception {
        if (args.length != 3 || !args[0].endsWith("/online_shop_test")) {
            throw new IllegalArgumentException("Укажите JDBC URL отдельной базы online_shop_test, пользователя и пароль.");
        }
        database = new DBConnection(args[0], args[1], args[2]);
        Database.initialize(database);
        Database.initialize(database);
        check(number("SELECT count(*) FROM customers") == 0, "test database is empty");
        CustomerRepository customers = new CustomerRepository(database);
        AuthService auth = new AuthService(customers);
        JdbcProductRepository products = new JdbcProductRepository(database);
        OrderRepository orders = new OrderRepository(database);
        StoreService store = new StoreService(products, orders);
        auth.register("alice", "1234", new BigDecimal("50000"));
        fails(() -> auth.register("alice", "abcd", BigDecimal.ZERO), "duplicate username");
        fails(() -> auth.login("alice", "wrong"), "wrong password");
        fails(() -> auth.register("empty", " ", BigDecimal.ZERO), "blank password");
        fails(() -> Money.parse("-1"), "negative balance");
        fails(() -> Money.parse("0.001"), "fractional kopecks rejected");
        Customer alice = auth.login("alice", "1234");
        check(!alice.getPasswordHash().equals("1234"), "password is hashed");
        check(!PasswordHasher.hash("1234").equals(PasswordHasher.hash("1234")), "random password salt");
        store.saveProduct(0, "Keyboard", new BigDecimal("100"), 4, "Accessories");
        store.saveProduct(0, "Mouse", new BigDecimal("50"), 5, "Accessories");
        store.saveProduct(0, "Laptop", new BigDecimal("200"), 1, "Electronics");
        List<Product> catalog = store.getCatalog();
        Product keyboard = named(catalog, "Keyboard");
        check(catalog.size() == 3, "product create/read");
        check(store.getCategories(catalog).size() == 2, "Set removes duplicate categories");
        check(store.filterAndSort(catalog, "", null, new SortByPrice()).get(0).getName().equals("Mouse"), "price Strategy");
        check(store.filterAndSort(catalog, "", null, new SortByName()).get(0).getName().equals("Keyboard"), "name Strategy");
        check(store.filterAndSort(catalog, "KEY", "Accessories", new SortByName()).size() == 1, "search and category");
        fails(() -> store.saveProduct(0, "bad", BigDecimal.ZERO, 1, "Accessories"), "zero price rejected");
        fails(() -> store.saveProduct(0, "bad", BigDecimal.ONE, -1, "Accessories"), "negative stock rejected");
        store.getCart().addProduct(keyboard);
        store.getCart().addProduct(keyboard);
        check(store.getCart().getItems().size() == 1 && store.getCart().getItems().get(0).getQuantity() == 2, "Map groups repeated product");
        fails(() -> store.getCart().changeQuantity(keyboard.getId(), 5), "cart stock limit");
        Order order = store.checkout(alice);
        check(order.getTotalPrice().compareTo(new BigDecimal("200")) == 0, "order total");
        check(store.getCart().isEmpty(), "cart cleared after commit");
        check(customers.findById(alice.getId()).getBalance().compareTo(new BigDecimal("49800")) == 0, "balance persisted");
        check(named(store.getCatalog(), "Keyboard").getStockQuantity() == 2, "stock decremented");
        check(orders.findByCustomer(alice.getId()).get(0).getItems().get(0).getQuantity() == 2, "order items persisted");
        store.saveProduct(keyboard.getId(), "Renamed", new BigDecimal("120"), 2, "Accessories");
        Order old = orders.findByCustomer(alice.getId()).get(0);
        check(old.getItems().get(0).getProductName().equals("Keyboard") && old.getItems().get(0).getPrice().compareTo(new BigDecimal("100")) == 0, "historical name and price snapshot");
        fails(() -> store.deleteProduct(keyboard.getId()), "referenced product protected");
        int mouseId = named(store.getCatalog(), "Mouse").getId();
        store.deleteProduct(mouseId);
        check(store.getCatalog().size() == 2, "product delete");
        fails(() -> store.checkout(alice), "empty checkout");
        auth.register("poor", "1234", BigDecimal.ZERO);
        Customer poor = auth.login("poor", "1234");
        store.getCart().addProduct(named(store.getCatalog(), "Renamed"));
        long ordersBefore = number("SELECT count(*) FROM orders");
        fails(() -> store.checkout(poor), "insufficient funds");
        check(number("SELECT count(*) FROM orders") == ordersBefore && !store.getCart().isEmpty(), "failed purchase preserves order count and cart");
        check(orders.findByCustomer(poor.getId()).isEmpty(), "customer history isolation");
        store.getCart().clearCart();
        store.getCart().addProduct(keyboard);
        fails(() -> store.checkout(alice), "changed price rejected");
        store.getCart().clearCart();

        // Сбой ПОСЛЕ вставки заказа и первой позиции проверяет полный rollback.
        store.saveProduct(0, "FailItem", BigDecimal.ONE, 5, "Accessories");
        execute("ALTER TABLE order_items ADD CONSTRAINT test_failure CHECK(product_name <> 'FailItem')");
        store.getCart().addProduct(named(store.getCatalog(), "Renamed"));
        store.getCart().addProduct(named(store.getCatalog(), "FailItem"));
        fails(() -> store.checkout(alice), "database error mid-transaction");
        check(number("SELECT count(*) FROM orders") == ordersBefore, "rollback removes order header");
        check(named(store.getCatalog(), "Renamed").getStockQuantity() == 2, "rollback restores earlier stock change");
        check(customers.findById(alice.getId()).getBalance().compareTo(new BigDecimal("49800")) == 0, "rollback preserves balance");
        check(store.getCart().getItems().size() == 2, "rollback preserves cart");
        execute("ALTER TABLE order_items DROP CONSTRAINT test_failure");
        store.getCart().clearCart();

        // Два покупателя одновременно пытаются купить последнюю единицу товара.
        auth.register("buyer1", "1234", new BigDecimal("1000"));
        auth.register("buyer2", "1234", new BigDecimal("1000"));
        Customer first = customers.findByUsername("buyer1");
        Customer second = customers.findByUsername("buyer2");
        Product last = named(store.getCatalog(), "Laptop");
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger successes = new AtomicInteger();
        AtomicInteger failures = new AtomicInteger();
        Thread one = purchaseThread(first, last, ready, start, successes, failures);
        Thread two = purchaseThread(second, last, ready, start, successes, failures);
        one.start(); two.start(); ready.await(); start.countDown(); one.join(); two.join();
        check(successes.get() == 1 && failures.get() == 1, "one concurrent buyer succeeds");
        check(named(store.getCatalog(), "Laptop").getStockQuantity() == 0, "no overselling");
        BigDecimal combined = customers.findById(first.getId()).getBalance().add(customers.findById(second.getId()).getBalance());
        check(combined.compareTo(new BigDecimal("1800")) == 0, "only successful buyer charged");
        AuthService restarted = new AuthService(new CustomerRepository(database));
        check(restarted.login("alice", "1234").getBalance().compareTo(new BigDecimal("49800")) == 0, "login and balance after new service instance");
        check(new OrderRepository(database).findByCustomer(alice.getId()).size() == 1, "history after new repository instance");
        auth.logout();
        check(auth.getCurrentUser() == null, "logout");
        System.out.println("PASS: " + checks + " integration checks");
    }

    private static Thread purchaseThread(Customer user, Product product, CountDownLatch ready, CountDownLatch start,
                                         AtomicInteger successes, AtomicInteger failures) {
        return new Thread(() -> {
            ready.countDown();
            try {
                start.await();
                new OrderRepository(database).checkout(user, List.of(new CartItem(product, 1)));
                successes.incrementAndGet();
            } catch (CustomException expected) { failures.incrementAndGet(); }
            catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        });
    }

    private static Product named(List<Product> products, String name) {
        for (Product product : products) if (product.getName().equals(name)) return product;
        throw new AssertionError("Missing " + name);
    }

    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
        checks++;
        System.out.println("OK: " + label);
    }

    private static void fails(Runnable action, String label) {
        try { action.run(); }
        catch (CustomException expected) { check(true, label); return; }
        throw new AssertionError("Expected failure: " + label);
    }

    private static long number(String sql) throws Exception {
        try (Connection c = database.getConnection(); Statement s = c.createStatement(); ResultSet r = s.executeQuery(sql)) {
            r.next(); return r.getLong(1);
        }
    }

    private static void execute(String sql) throws Exception {
        try (Connection c = database.getConnection(); Statement s = c.createStatement()) { s.execute(sql); }
    }
}
