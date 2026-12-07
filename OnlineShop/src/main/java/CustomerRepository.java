import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CustomerRepository {
    private final DBConnection database;
    public CustomerRepository(DBConnection database) { this.database = database; }

    public void add(String username, String password, BigDecimal balance) {
        String sql = "INSERT INTO customers(username, password_hash, balance) VALUES (?, ?, ?)";
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, password);
            statement.setBigDecimal(3, balance);
            statement.executeUpdate();
        } catch (SQLException e) { throw DbErrors.convert(e); }
    }

    public Customer findByUsername(String username) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM customers WHERE username = ?")) {
            statement.setString(1, username);
            try (ResultSet rows = statement.executeQuery()) { return rows.next() ? read(rows) : null; }
        } catch (SQLException e) { throw DbErrors.convert(e); }
    }

    public Customer findById(int id) {
        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM customers WHERE id = ?")) {
            statement.setInt(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) throw new CustomException("Покупатель не найден.");
                return read(rows);
            }
        } catch (SQLException e) { throw DbErrors.convert(e); }
    }

    static Customer read(ResultSet row) throws SQLException {
        return new Customer(row.getInt("id"), row.getString("username"),
                row.getString("password_hash"), row.getBigDecimal("balance"), row.getString("role"));
    }
}