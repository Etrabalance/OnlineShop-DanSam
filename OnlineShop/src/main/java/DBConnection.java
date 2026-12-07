import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
    private final String url;
    private final String user;
    private final String password;

    public DBConnection(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    public static DBConnection fromFile() {
        Properties settings = new Properties();
        Path file = Path.of("db.properties");
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            settings.load(reader);
        } catch (IOException e) {
            throw new CustomException("Создайте db.properties рядом с pom.xml по образцу db.properties.example.\n"
                    + "Рабочая папка: " + Path.of("").toAbsolutePath(), e);
        }
        String url = settings.getProperty("db.url", "").trim();
        String user = settings.getProperty("db.user", "").trim();
        if (url.isEmpty() || user.isEmpty()) throw new CustomException("Заполните db.url и db.user в db.properties.");
        return new DBConnection(url, user, settings.getProperty("db.password", ""));
    }

    // Для каждой операции — своё соединение. Один Connection не делится между потоками.
    public Connection getConnection() throws SQLException {
        Properties settings = new Properties();
        settings.setProperty("user", user);
        settings.setProperty("password", password);
        settings.setProperty("connectTimeout", "5");
        settings.setProperty("socketTimeout", "30");
        return DriverManager.getConnection(url, settings);
    }
}
