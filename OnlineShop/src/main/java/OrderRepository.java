import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class OrderRepository {
    private final DBConnection database;
    public OrderRepository(DBConnection database) { this.database = database; }

    // Весь заказ — одна транзакция. FOR UPDATE защищает баланс и остатки от одновременных покупок.
    public Order checkout(Customer user, List<CartItem> cartItems) {
        if (cartItems.isEmpty()) throw new CustomException("Корзина пуста.");
        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Customer buyer = lockCustomer(connection, user.getId());
                List<CartItem> sorted = new ArrayList<>(cartItems);
                sorted.sort(Comparator.comparingInt(item -> item.getProduct().getId()));
                List<OrderItem> items = new ArrayList<>();
                BigDecimal total = new BigDecimal("0.00");
                for (CartItem cartItem : sorted) {
                    Product product = lockProduct(connection, cartItem.getProduct().getId());
                    int quantity = cartItem.getQuantity();
                    if (quantity < 1 || product.getStockQuantity() < quantity) {
                        throw new CustomException("Недостаточно товара «" + product.getName() + "». Обновите каталог и корзину.");
                    }
                    if (product.getPrice().compareTo(cartItem.getProduct().getPrice()) != 0) {
                        throw new CustomException("Цена товара «" + product.getName() + "» изменилась. Удалите его из корзины и добавьте заново.");
                    }
                    OrderItem item = new OrderItem(product.getId(), product.getName(), quantity, product.getPrice());
                    items.add(item);
                    total = total.add(item.getTotal());
                }
                Payment payment = new Payment(total);
                payment.processPayment(buyer);
                LocalDate date = LocalDate.now();
                int orderId = insertOrder(connection, buyer.getId(), date, total);
                for (OrderItem item : items) {
                    try (PreparedStatement statement = connection.prepareStatement(
                            "INSERT INTO order_items(order_id, product_id, quantity, price, product_name) VALUES (?, ?, ?, ?, ?)")) {
                        statement.setInt(1, orderId);
                        statement.setInt(2, item.getProductId());
                        statement.setInt(3, item.getQuantity());
                        statement.setBigDecimal(4, item.getPrice());
                        statement.setString(5, item.getProductName());
                        statement.executeUpdate();
                    }
                    try (PreparedStatement statement = connection.prepareStatement("UPDATE products SET stock=stock-? WHERE id=?")) {
                        statement.setInt(1, item.getQuantity());
                        statement.setInt(2, item.getProductId());
                        statement.executeUpdate();
                    }
                }
                try (PreparedStatement statement = connection.prepareStatement("UPDATE customers SET balance=? WHERE id=?")) {
                    statement.setBigDecimal(1, buyer.getBalance());
                    statement.setInt(2, buyer.getId());
                    statement.executeUpdate();
                }
                connection.commit();
                user.setBalance(buyer.getBalance());
                return new Order(orderId, buyer.getId(), date, items, total, "Оплачен");
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) { throw DbErrors.convert(e); }
    }

    private Customer lockCustomer(Connection connection, int id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM customers WHERE id=? FOR UPDATE")) {
            statement.setInt(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) throw new CustomException("Покупатель не найден.");
                return CustomerRepository.read(rows);
            }
        }
    }

    private Product lockProduct(Connection connection, int id) throws SQLException {
        String sql = "SELECT p.*, c.name AS category FROM products p JOIN categories c ON p.category_id=c.id WHERE p.id=? FOR UPDATE OF p";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) throw new CustomException("Товар удалён из каталога. Уберите его из корзины.");
                return JdbcProductRepository.read(rows);
            }
        }
    }

    private int insertOrder(Connection connection, int customerId, LocalDate date, BigDecimal total) throws SQLException {
        String sql = "INSERT INTO orders(customer_id, order_date, status, total_amount) VALUES (?, ?, 'Оплачен', ?) RETURNING id";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, customerId);
            statement.setObject(2, date);
            statement.setBigDecimal(3, total);
            try (ResultSet rows = statement.executeQuery()) { rows.next(); return rows.getInt(1); }
        }
    }

    public List<Order> findByCustomer(int customerId) {
        List<Order> orders = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM orders WHERE customer_id=? ORDER BY id DESC")) {
            statement.setInt(1, customerId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    int id = rows.getInt("id");
                    orders.add(new Order(id, customerId, rows.getObject("order_date", LocalDate.class),
                            readItems(connection, id), rows.getBigDecimal("total_amount"), rows.getString("status")));
                }
            }
            return orders;
        } catch (SQLException e) { throw DbErrors.convert(e); }
    }

    private List<OrderItem> readItems(Connection connection, int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT * FROM order_items WHERE order_id=? ORDER BY id")) {
            statement.setInt(1, orderId);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) items.add(new OrderItem(rows.getInt("product_id"), rows.getString("product_name"),
                        rows.getInt("quantity"), rows.getBigDecimal("price")));
            }
        }
        return items;
    }
}
