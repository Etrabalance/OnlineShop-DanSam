import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginFrame extends JFrame {
    private final AuthService auth;
    private final StoreService store;
    private final CustomerRepository customers;
    private final JTextField username = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);

    public LoginFrame(AuthService auth, StoreService store, CustomerRepository customers) {
        super("OnlineShop — вход");
        this.auth = auth;
        this.store = store;
        this.customers = customers;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.setBackground(AppStyle.BACKGROUND);
        JPanel header = new JPanel(new BorderLayout(0, 8));
        JLabel title = new JLabel("Интернет-магазин");
        AppStyle.styleHeader(header, title);
        header.add(title, BorderLayout.NORTH);
        JLabel subtitle = new JLabel("Войдите или создайте новый аккаунт");
        subtitle.setForeground(java.awt.Color.WHITE);
        header.add(subtitle, BorderLayout.SOUTH);
        panel.add(header, BorderLayout.NORTH);
        JPanel fields = new JPanel(new GridLayout(2, 2, 10, 10));
        fields.add(new JLabel("Логин:")); fields.add(username);
        fields.add(new JLabel("Пароль:")); fields.add(password);
        AppStyle.styleForm(fields);
        AppStyle.styleCard(fields);
        panel.add(fields, BorderLayout.CENTER);
        JPanel buttons = new JPanel();
        JButton login = new JButton("Войти");
        JButton register = new JButton("Регистрация");
        AppStyle.primary(login);
        AppStyle.styleButton(register);
        buttons.setOpaque(false);
        buttons.add(login); buttons.add(register);
        panel.add(buttons, BorderLayout.SOUTH);
        login.addActionListener(event -> login());
        register.addActionListener(event -> register());
        getRootPane().setDefaultButton(login);
        setContentPane(panel);
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    private void login() {
        String login = username.getText();
        String secret = new String(password.getPassword());
        Async.run(this, () -> auth.login(login, secret), customer -> {
            password.setText("");
            new ShopFrame(auth, store, customers).setVisible(true);
            dispose();
        });
    }

    private void register() {
        JTextField login = new JTextField();
        JPasswordField secret = new JPasswordField();
        JTextField balance = new JTextField("50000.00");
        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.add(new JLabel("Логин:")); form.add(login);
        form.add(new JLabel("Пароль:")); form.add(secret);
        form.add(new JLabel("Начальный баланс, тг.:")); form.add(balance);
        AppStyle.styleForm(form);
        if (JOptionPane.showConfirmDialog(this, form, "Регистрация", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        try {
            String loginText = login.getText();
            String passwordText = new String(secret.getPassword());
            BigDecimal amount = Money.parse(balance.getText());
            Async.run(this, () -> {
                auth.register(loginText, passwordText, amount);
                return loginText.trim();
            }, registered -> {
                username.setText(registered);
                password.setText("");
                JOptionPane.showMessageDialog(this, "Аккаунт создан. Введите пароль и войдите.");
            });
        } catch (CustomException e) { Async.showError(this, e); }
    }
}
