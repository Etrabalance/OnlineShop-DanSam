import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppStyle.configure();
            JFrame startup = new JFrame("OnlineShop");
            startup.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            startup.pack();
            startup.setLocationRelativeTo(null);
            Async.run(startup, () -> {
                DBConnection database = DBConnection.fromFile();
                Database.initialize(database);
                return database;
            }, database -> {
                CustomerRepository customers = new CustomerRepository(database);
                AuthService auth = new AuthService(customers);
                StoreService store = new StoreService(new JdbcProductRepository(database), new OrderRepository(database));
                new LoginFrame(auth, store, customers).setVisible(true);
                startup.dispose();
            });
        });
    }
}



