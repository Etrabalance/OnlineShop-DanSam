import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcProductRepository implements ProductRepository {
    private final DBConnection database;
    public JdbcProductRepository(DBConnection database) { this.database = database; }

    @Override
    public List<Product> findAll() {
        String sql = "SELECT p.*, c.name AS category FROM products p JOIN categories c ON c.id=p.category_id ORDER BY p.id";
        List<Product> products = new ArrayList<>();
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) products.add(read(rows));
            return products;
        } catch (SQLException e) { throw DbErrors.convert(e); }
    }

    @Override public void add(Product product) { save(product, false); }
    @Override public void update(Product product) { save(product, true); }

    private void save(Product product, boolean edit) {
        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int categoryId;
                String categorySql = "INSERT INTO categories(name) VALUES (?) ON CONFLICT(name) DO UPDATE SET name=EXCLUDED.name RETURNING id";
                try (PreparedStatement statement = connection.prepareStatement(categorySql)) {
                    statement.setString(1, product.getCategory());
                    try (ResultSet result = statement.executeQuery()) { result.next(); categoryId = result.getInt(1); }
                }
                String sql = edit
                        ? "UPDATE products SET name=?, price=?, stock=?, category_id=? WHERE id=?"
                        : "INSERT INTO products(name, price, stock, category_id) VALUES (?, ?, ?, ?)";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, product.getName());
                    statement.setBigDecimal(2, product.getPrice());
                    statement.setInt(3, product.getStockQuantity());
                    statement.setInt(4, categoryId);
                    if (edit) statement.setInt(5, product.getId());
                    if (statement.executeUpdate() != 1) throw new CustomException("Товар уже удалён. Обновите каталог.");
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) { throw DbErrors.convert(e); }
    }

    @Override
    public void delete(int id) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM products WHERE id=?")) {
            statement.setInt(1, id);
            if (statement.executeUpdate() != 1) throw new CustomException("Товар уже удалён.");
        } catch (SQLException e) { throw DbErrors.convert(e); }
    }

    static Product read(ResultSet row) throws SQLException {
        return new Product(row.getInt("id"), row.getString("name"), row.getBigDecimal("price"),
                row.getInt("stock"), row.getString("category"));
    }

    // Только по кнопке пользователя. Повторный запуск не меняет существующие товары.
    @Override
    public int addSampleProducts() {
        String sql = "INSERT INTO products(name,price,stock,category_id) "
                + "SELECT v.name,v.price,v.stock,c.id FROM (VALUES "
                + "('Смартфон',150000.00,10,'Электроника'),"
                + "('Ноутбук',350000.00,5,'Электроника'),"
                + "('Наушники',25000.00,15,'Аксессуары'),"
                + "('Планшет',120000.00,8,'Электроника')) AS v(name,price,stock,category) "
                + "JOIN categories c ON c.name=v.category "
                + "WHERE NOT EXISTS (SELECT 1 FROM products p WHERE p.name=v.name)";
        try (Connection connection = database.getConnection()) {
            connection.setAutoCommit(false);
            try {
                // Одинаковый порядок блокировок у двух одновременных загрузок.
                try (PreparedStatement lock = connection.prepareStatement("LOCK TABLE categories, products IN SHARE ROW EXCLUSIVE MODE")) {
                    lock.execute();
                }
                try (PreparedStatement categories = connection.prepareStatement(
                        "INSERT INTO categories(name) VALUES ('Электроника'),('Аксессуары') ON CONFLICT(name) DO NOTHING")) {
                    categories.executeUpdate();
                }
                int added;
                try (PreparedStatement statement = connection.prepareStatement(sql)) { added = statement.executeUpdate(); }
                connection.commit();
                return added;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) { throw DbErrors.convert(e); }
    }
}
