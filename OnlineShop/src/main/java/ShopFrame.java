import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class ShopFrame extends JFrame {
    private final AuthService auth;
    private final StoreService store;
    private final CustomerRepository customers;
    private final Customer user;
    private final JLabel userLabel = new JLabel();
    private final JLabel totalLabel = new JLabel();
    private final JLabel catalogStatus = new JLabel("Загрузка каталога…");
    private final JLabel footer = new JLabel("Загрузка данных…");
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pages = new JPanel(pageLayout);
    private final Map<String, JButton> navigation = new LinkedHashMap<>();
    private final CardLayout catalogLayout = new CardLayout();
    private final JPanel catalogBody = new JPanel(catalogLayout);
    private final JTextField search = new JTextField(15);
    private final JComboBox<String> category = new JComboBox<>();
    private final JComboBox<String> sort = new JComboBox<>(new String[]{"По названию", "По цене"});
    private final DefaultTableModel catalogModel = model("ID", "Товар", "Категория", "Цена, тг.", "Остаток");
    private final DefaultTableModel cartModel = model("ID", "Товар", "Цена, тг.", "Количество", "Сумма, тг.");
    private final DefaultTableModel orderModel = model("№ заказа", "Дата", "Сумма, тг.", "Статус");
    private final DefaultTableModel adminModel = model("ID", "Товар", "Категория", "Цена, тг.", "Остаток");
    private final JTable catalogTable = table(catalogModel);
    private final JTable cartTable = table(cartModel);
    private final JTable orderTable = table(orderModel);
    private final JTable adminTable = table(adminModel);
    private List<Product> catalog = new ArrayList<>();
    private List<Product> displayedProducts = new ArrayList<>();
    private List<Order> history = new ArrayList<>();
    private List<CartItem> cartRows = new ArrayList<>();

    public ShopFrame(AuthService auth, StoreService store, CustomerRepository customers) {
        super("OnlineShop — интернет-магазин");
        this.auth = auth;
        this.store = store;
        this.customers = customers;
        this.user = auth.getCurrentUser();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(AppStyle.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JPanel top = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Интернет-магазин");
        AppStyle.styleHeader(top, title);
        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 6));
        heading.setOpaque(false);
        heading.add(title);
        userLabel.setForeground(Color.WHITE);
        heading.add(userLabel);
        top.add(heading, BorderLayout.CENTER);
        JPanel actions = new JPanel();
        actions.setOpaque(false);
        actions.add(button("Обновить данные", this::reload));
        actions.add(button("Выйти из аккаунта", this::logout));
        top.add(actions, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);
        pages.setOpaque(false);
        pages.add(page("Каталог товаров", "Выберите товар и добавьте его в корзину.", catalogPanel()), "Каталог");
        pages.add(page("Корзина", "Проверьте количество и сумму перед покупкой.", cartPanel()), "Корзина");
        pages.add(page("Мои заказы", "Ваши покупки и их состав сохраняются между запусками.", ordersPanel()), "Мои заказы");
        if (user.isAdmin()) pages.add(page("Управление товарами", "Добавляйте товары, меняйте цены и остатки.", adminPanel()), "Товары");
        root.add(pages, BorderLayout.CENTER);
        root.add(sidebar(), BorderLayout.WEST);
        footer.setForeground(AppStyle.SIDEBAR);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);
        setSize(1160, 760);
        setMinimumSize(new java.awt.Dimension(1080, 680));
        setLocationRelativeTo(null);
        updateUserLabel();
        renderCart();
        showPage("Каталог");
        // Запускается после показа окна, чтобы результат не был отброшен как для закрытого окна.
        javax.swing.SwingUtilities.invokeLater(this::reload);
    }

    private JPanel sidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        AppStyle.styleSidebar(sidebar);
        sidebar.setPreferredSize(new Dimension(180, 0));
        JLabel label = new JLabel("МАГАЗИН");
        label.setFont(AppStyle.BUTTON_FONT);
        label.setForeground(AppStyle.SELECTED);
        label.setBorder(BorderFactory.createEmptyBorder(0, 10, 16, 0));
        sidebar.add(label);
        String[] sections = user.isAdmin() ? new String[]{"Каталог", "Корзина", "Мои заказы", "Товары"} : new String[]{"Каталог", "Корзина", "Мои заказы"};
        for (String name : sections) {
            JButton item = button(name, () -> showPage(name));
            item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            item.setAlignmentX(LEFT_ALIGNMENT);
            navigation.put(name, item);
            sidebar.add(item);
            sidebar.add(Box.createVerticalStrut(8));
        }
        sidebar.add(Box.createVerticalGlue());
        JLabel hint = new JLabel("<html>Учебный проект<br>Java + PostgreSQL</html>");
        hint.setForeground(AppStyle.SELECTED);
        hint.setFont(new Font("SansSerif", Font.PLAIN, 12));
        hint.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 0));
        sidebar.add(hint);
        return sidebar;
    }

    private void showPage(String name) {
        pageLayout.show(pages, name);
        navigation.forEach((key, value) -> AppStyle.navigation(value, key.equals(name)));
    }

    private JPanel page(String title, String description, JPanel body) {
        JPanel card = new JPanel(new BorderLayout(0, 18));
        AppStyle.styleCard(card);
        JPanel labels = new JPanel(new GridLayout(2, 1, 0, 6));
        JLabel heading = new JLabel(title);
        heading.setFont(new Font("SansSerif", Font.BOLD, 20));
        heading.setForeground(AppStyle.TEXT);
        JLabel detail = new JLabel(description);
        detail.setForeground(new Color(105, 96, 120));
        labels.add(heading); labels.add(detail);
        card.add(labels, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private JPanel catalogPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        JPanel filters = new JPanel(new GridLayout(2, 1, 0, 8));
        JPanel query = new JPanel(new BorderLayout(10, 0));
        JPanel choices = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        category.addItem("Все категории");
        category.setPreferredSize(new Dimension(200, 38));
        sort.setPreferredSize(new Dimension(160, 38));
        query.add(new JLabel("Название:"), BorderLayout.WEST);
        query.add(search, BorderLayout.CENTER);
        query.add(button("Найти / применить", this::renderCatalog), BorderLayout.EAST);
        choices.add(new JLabel("Категория:")); choices.add(category);
        choices.add(new JLabel("Порядок:")); choices.add(sort);
        filters.add(query); filters.add(choices);
        AppStyle.styleForm(filters);
        search.addActionListener(event -> renderCatalog());
        panel.add(filters, BorderLayout.NORTH);
        JPanel rows = new JPanel(new BorderLayout(0, 8));
        rows.add(AppStyle.scroll(catalogTable), BorderLayout.CENTER);
        rows.add(catalogStatus, BorderLayout.SOUTH);
        catalogBody.add(rows, "table");
        JPanel empty = new JPanel(new java.awt.GridBagLayout());
        JPanel message = new JPanel();
        message.setLayout(new BoxLayout(message, BoxLayout.Y_AXIS));
        JLabel emptyTitle = new JLabel("Каталог пока пуст");
        emptyTitle.setFont(new Font("SansSerif", Font.BOLD, 22));
        emptyTitle.setForeground(AppStyle.PRIMARY);
        emptyTitle.setAlignmentX(CENTER_ALIGNMENT);
        JLabel emptyText = new JLabel("Загрузите четыре начальных товара или добавьте свои в разделе «Товары».");
        emptyText.setAlignmentX(CENTER_ALIGNMENT);
        emptyText.setFont(new Font("SansSerif", Font.PLAIN, 12));
        JButton load = button("Загрузить товары", this::loadSamples);
        AppStyle.primary(load);
        load.setAlignmentX(CENTER_ALIGNMENT);
        message.add(emptyTitle); message.add(Box.createVerticalStrut(12));
        message.add(emptyText); message.add(Box.createVerticalStrut(20)); message.add(load);
        empty.add(message);
        catalogBody.add(empty, "empty");
        panel.add(catalogBody, BorderLayout.CENTER);
        JButton add = button("Добавить выбранный товар в корзину", () -> {
            Product product = selectedProduct(catalogTable, displayedProducts);
            store.getCart().addProduct(product);
            renderCart();
        });
        AppStyle.primary(add);
        panel.add(add, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel cartPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.add(AppStyle.scroll(cartTable), BorderLayout.CENTER);
        JPanel bottom = new JPanel();
        bottom.add(totalLabel);
        bottom.add(button("Количество", this::changeQuantity));
        bottom.add(button("Убрать товар", () -> {
            CartItem item = selectedCartItem();
            store.getCart().removeProduct(item.getProduct().getId());
            renderCart();
        }));
        bottom.add(button("Очистить", () -> { store.getCart().clearCart(); renderCart(); }));
        JButton buy = button("Купить", this::checkout);
        AppStyle.primary(buy);
        bottom.add(buy);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel ordersPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.add(AppStyle.scroll(orderTable), BorderLayout.CENTER);
        panel.add(button("Состав заказа", () -> {
            int row = selectedRow(orderTable);
            Order order = history.get(row);
            StringBuilder text = new StringBuilder("Заказ №" + order.getOrderId() + "\n\n");
            for (OrderItem item : order.getItems()) {
                text.append(item.getProductName()).append(" — ").append(item.getQuantity())
                        .append(" шт. × ").append(item.getPrice()).append(" = ").append(item.getTotal()).append(" тг.\n");
            }
            text.append("\nИтого: ").append(order.getTotalPrice()).append(" тг.");
            JTextArea area = new JTextArea(text.toString(), 12, 50);
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Состав заказа", JOptionPane.INFORMATION_MESSAGE);
        }), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel adminPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.add(AppStyle.scroll(adminTable), BorderLayout.CENTER);
        JPanel buttons = new JPanel();
        buttons.add(button("Загрузить товары", this::loadSamples));
        buttons.add(button("Добавить", () -> editProduct(null)));
        buttons.add(button("Изменить", () -> editProduct(selectedProduct(adminTable, catalog))));
        buttons.add(button("Удалить", () -> {
            Product product = selectedProduct(adminTable, catalog);
            if (JOptionPane.showConfirmDialog(this, "Удалить «" + product.getName() + "»?", "Удаление товара",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            Async.run(this, () -> { store.deleteProduct(product.getId()); return true; }, result -> {
                store.getCart().removeProduct(product.getId());
                renderCart();
                reload();
            });
        }));
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private void editProduct(Product product) {
        JTextField name = new JTextField(product == null ? "" : product.getName());
        JTextField price = new JTextField(product == null ? "" : product.getPrice().toPlainString());
        JTextField stock = new JTextField(product == null ? "0" : Integer.toString(product.getStockQuantity()));
        JTextField group = new JTextField(product == null ? "" : product.getCategory());
        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.add(new JLabel("Название:")); form.add(name);
        form.add(new JLabel("Цена, тг.:")); form.add(price);
        form.add(new JLabel("Остаток:")); form.add(stock);
        form.add(new JLabel("Категория:")); form.add(group);
        AppStyle.styleForm(form);
        if (JOptionPane.showConfirmDialog(this, form, product == null ? "Новый товар" : "Изменение товара",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        BigDecimal amount = Money.parse(price.getText());
        int quantity = integer(stock.getText());
        String title = name.getText();
        String categoryName = group.getText();
        int id = product == null ? 0 : product.getId();
        Async.run(this, () -> {
            store.saveProduct(id, title, amount, quantity, categoryName);
            return true;
        }, result -> reload());
    }

    private void changeQuantity() {
        CartItem item = selectedCartItem();
        String input = JOptionPane.showInputDialog(this, "Количество:", item.getQuantity());
        if (input == null) return;
        store.getCart().changeQuantity(item.getProduct().getId(), integer(input));
        renderCart();
    }

    private void checkout() {
        if (store.getCart().isEmpty()) throw new CustomException("Корзина пуста.");
        if (JOptionPane.showConfirmDialog(this, "Купить товары на " + store.getCart().getTotalPrice() + " тг.?",
                "Подтверждение покупки", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Async.run(this, () -> store.checkout(user), order -> {
            renderCart();
            updateUserLabel();
            JOptionPane.showMessageDialog(this, "Заказ №" + order.getOrderId() + " оплачен. Сумма: " + order.getTotalPrice() + " тг.");
            reload();
        });
    }

    private void reload() {
        Async.run(this, () -> new ShopData(store.getCatalog(), store.getOrderHistory(user), customers.findById(user.getId())), data -> {
            catalog = data.products;
            history = data.orders;
            user.setBalance(data.customer.getBalance());
            Object previousCategory = category.getSelectedItem();
            category.removeAllItems();
            category.addItem("Все категории");
            List<String> names = new ArrayList<>(store.getCategories(catalog));
            Collections.sort(names);
            for (String name : names) category.addItem(name);
            if (previousCategory != null && names.contains(previousCategory.toString())) category.setSelectedItem(previousCategory);
            renderCatalog();
            adminModel.setRowCount(0);
            for (Product product : catalog) addProductRow(adminModel, product);
            orderModel.setRowCount(0);
            for (Order order : history) orderModel.addRow(new Object[]{order.getOrderId(), order.getDate(), order.getTotalPrice(), order.getStatus()});
            updateUserLabel();
            footer.setText("Товаров: " + catalog.size() + "    •    Заказов: " + history.size());
        });
    }

    private void loadSamples() {
        Async.run(this, store::loadSampleProducts, added -> {
            search.setText("");
            category.setSelectedIndex(0);
            JOptionPane.showMessageDialog(this, added == 0 ? "Начальные товары уже есть в каталоге."
                    : "Добавлено товаров: " + added + ". Существующие товары сохранены.");
            reload();
        });
    }

    private void renderCatalog() {
        ProductSortStrategy strategy = sort.getSelectedIndex() == 1 ? new SortByPrice() : new SortByName();
        String group = category.getSelectedIndex() <= 0 ? null : (String) category.getSelectedItem();
        displayedProducts = store.filterAndSort(catalog, search.getText(), group, strategy);
        catalogModel.setRowCount(0);
        for (Product product : displayedProducts) addProductRow(catalogModel, product);
        catalogLayout.show(catalogBody, catalog.isEmpty() ? "empty" : "table");
        catalogStatus.setText(displayedProducts.isEmpty() ? "По этому запросу товары не найдены. Измените поиск или категорию."
                : "Показано: " + displayedProducts.size() + " из " + catalog.size());
    }

    private void renderCart() {
        cartRows = store.getCart().getItems();
        cartModel.setRowCount(0);
        for (CartItem item : cartRows) cartModel.addRow(new Object[]{item.getProduct().getId(), item.getProduct().getName(),
                item.getProduct().getPrice(), item.getQuantity(), item.getTotal()});
        totalLabel.setText("Итого: " + store.getCart().getTotalPrice() + " тг.");
    }

    private void updateUserLabel() { userLabel.setText((user.isAdmin() ? "Администратор: " : "Покупатель: ") + user.getUsername() + "    Баланс: " + user.getBalance() + " тг."); }

    private void logout() {
        store.getCart().clearCart();
        auth.logout();
        new LoginFrame(auth, store, customers).setVisible(true);
        dispose();
    }

    private CartItem selectedCartItem() { return cartRows.get(selectedRow(cartTable)); }
    private Product selectedProduct(JTable table, List<Product> products) { return products.get(selectedRow(table)); }

    private static int selectedRow(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) throw new CustomException("Сначала выберите строку в таблице.");
        return table.convertRowIndexToModel(row);
    }

    private static int integer(String text) {
        try { return Integer.parseInt(text.trim()); }
        catch (NumberFormatException e) { throw new CustomException("Введите целое число в допустимом диапазоне."); }
    }

    private JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        AppStyle.styleButton(button);
        button.addActionListener(event -> {
            try { action.run(); }
            catch (RuntimeException e) { Async.showError(this, e); }
        });
        return button;
    }

    private static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    private static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        AppStyle.styleTable(table);
        table.getColumnModel().getColumn(0).setMaxWidth(100);
        return table;
    }

    private static void addProductRow(DefaultTableModel model, Product product) {
        model.addRow(new Object[]{product.getId(), product.getName(), product.getCategory(), product.getPrice(), product.getStockQuantity()});
    }

    private static class ShopData {
        final List<Product> products;
        final List<Order> orders;
        final Customer customer;
        ShopData(List<Product> products, List<Order> orders, Customer customer) {
            this.products = products; this.orders = orders; this.customer = customer;
        }
    }
}
