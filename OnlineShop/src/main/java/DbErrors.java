import java.sql.SQLException;

public final class DbErrors {
    private DbErrors() { }
    public static CustomException convert(SQLException error) {
        String state = error.getSQLState();
        String message;
        if ("23505".equals(state)) message = "Такая запись уже существует. Проверьте логин или название категории.";
        else if ("23503".equals(state)) message = "Запись связана с другими данными. Товар из истории заказов удалять нельзя.";
        else if ("28P01".equals(state)) message = "Неверный пользователь или пароль PostgreSQL в db.properties.";
        else if ("3D000".equals(state)) message = "База не найдена. Создайте internet_shop и проверьте db.url.";
        else if (state != null && state.startsWith("08")) message = "Нет связи с PostgreSQL. Проверьте сервер, адрес, порт и JDBC-драйвер.";
        else if ("23514".equals(state) || "22003".equals(state)) message = "Значение выходит за допустимые границы базы данных.";
        else message = "Ошибка базы данных (SQLSTATE " + state + "). Подробности — в консоли IntelliJ.";
        return new CustomException(message, error);
    }
}
