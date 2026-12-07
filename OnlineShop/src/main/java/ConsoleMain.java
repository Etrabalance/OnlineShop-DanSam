import java.util.List;
import java.util.Scanner;

// Консольное меню первоначального проекта сохранено как дополнительный способ запуска.
// Основной графический интерфейс запускается через Main.
public class ConsoleMain {
    public static void main(String[] args) {
        try {
            DBConnection database = DBConnection.fromFile();
            Database.initialize(database);
            AuthService auth = new AuthService(new CustomerRepository(database));
            StoreService store = new StoreService(new JdbcProductRepository(database), new OrderRepository(database));
            try (Scanner scanner = new Scanner(System.in)) {
                boolean running = true;
                while (running) {
                    try {
                        if (auth.getCurrentUser() == null) {
                            System.out.println("\n1. Войти\n2. Зарегистрироваться\n0. Выход");
                            switch (scanner.nextLine()) {
                                case "1":
                                    auth.login(input(scanner, "Логин"), input(scanner, "Пароль"));
                                    break;
                                case "2":
                                    String username = input(scanner, "Логин");
                                    String password = input(scanner, "Пароль");
                                    auth.register(username, password, Money.parse(input(scanner, "Начальный баланс")));
                                    System.out.println("Аккаунт создан.");
                                    break;
                                case "0": running = false; break;
                                default: System.out.println("Неизвестный пункт.");
                            }
                        } else {
                            Customer user = auth.getCurrentUser();
                            user.printUserInfo();
                            System.out.println("\n1. Каталог\n2. Добавить в корзину\n3. Корзина\n4. Купить\n5. История заказов\n6. Выйти из аккаунта\n0. Выход");
                            switch (scanner.nextLine()) {
                                case "1": store.showCatalog(); break;
                                case "2":
                                    store.showCatalog();
                                    int id = Integer.parseInt(input(scanner, "ID товара"));
                                    List<Product> catalog = store.getCatalog();
                                    Product selected = null;
                                    for (Product product : catalog) if (product.getId() == id) selected = product;
                                    if (selected == null) throw new CustomException("Товар не найден.");
                                    store.getCart().addProduct(selected);
                                    break;
                                case "3": store.getCart().printCart(); break;
                                case "4": store.checkout(user).printOrderInfo(); break;
                                case "5": store.showOrderHistory(user); break;
                                case "6": store.getCart().clearCart(); auth.logout(); break;
                                case "0": running = false; break;
                                default: System.out.println("Неизвестный пункт.");
                            }
                        }
                    } catch (CustomException | NumberFormatException e) {
                        System.out.println("Ошибка: " + e.getMessage());
                    }
                }
            }
        } catch (CustomException e) {
            System.err.println(e.getMessage());
        }
    }

    private static String input(Scanner scanner, String label) {
        System.out.print(label + ": ");
        return scanner.nextLine();
    }
}
