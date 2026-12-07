import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {
    private Database() { }

    public static void initialize(DBConnection database) {
        try (InputStream input = Database.class.getResourceAsStream("/database.sql")) {
            if (input == null) throw new CustomException("Не найден ресурс database.sql.");
            String sql = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            try (Connection connection = database.getConnection()) {
                connection.setAutoCommit(false);
                try (Statement statement = connection.createStatement()) {
                    statement.execute(sql);
                    connection.commit();
                } catch (SQLException e) {
                    connection.rollback();
                    throw e;
                }
            }
        } catch (IOException e) {
            throw new CustomException("Не удалось прочитать database.sql.", e);
        } catch (SQLException e) {
            throw DbErrors.convert(e);
        }
    }
}
