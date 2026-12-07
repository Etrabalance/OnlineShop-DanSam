import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class StoreService {
    private final ProductRepository products;
    private final OrderRepository orders;
    private final Cart cart = new Cart();

    public StoreService(ProductRepository products, OrderRepository orders) {
        this.products = products;
        this.orders = orders;
    }

    public List<Product> getCatalog() { return products.findAll(); }
    public Cart getCart() { return cart; }

    public List<Product> filterAndSort(List<Product> catalog, String search, String category, ProductSortStrategy strategy) {
        List<Product> result = new ArrayList<>();
        String query = search.trim().toLowerCase(Locale.ROOT);
        for (Product product : catalog) {
            if (product.getName().toLowerCase(Locale.ROOT).contains(query)
                    && (category == null || category.equals(product.getCategory()))) result.add(product);
        }
        strategy.sort(result);
        return result;
    }

    // Set убирает повторяющиеся категории для фильтра каталога.
    public Set<String> getCategories(List<Product> catalog) {
        Set<String> categories = new HashSet<>();
        for (Product product : catalog) categories.add(product.getCategory());
        return categories;
    }

    public void saveProduct(int id, String name, BigDecimal price, int stock, String category) {
        name = name.trim();
        category = category.trim();
        if (name.isEmpty() || name.length() > 150) throw new CustomException("Название: от 1 до 150 символов.");
        if (category.isEmpty() || category.length() > 100) throw new CustomException("Категория: от 1 до 100 символов.");
        if (stock < 0) throw new CustomException("Остаток не может быть отрицательным.");
        price = Money.valid(price);
        if (price.signum() == 0) throw new CustomException("Цена должна быть больше нуля.");
        Product product = new Product(id, name, price, stock, category);
        if (id == 0) products.add(product); else products.update(product);
    }

    public void deleteProduct(int id) { products.delete(id); }

    public int loadSampleProducts() { return products.addSampleProducts(); }

    public Order checkout(Customer customer) {
        if (customer == null) throw new CustomException("Сначала войдите в аккаунт.");
        Order order = orders.checkout(customer, cart.getItems());
        cart.clearCart();
        return order;
    }

    public List<Order> getOrderHistory(Customer customer) { return orders.findByCustomer(customer.getId()); }
    public void showCatalog() { for (Product product : getCatalog()) product.printProductInfo(); }
    public void showOrderHistory(Customer customer) {
        List<Order> history = getOrderHistory(customer);
        if (history.isEmpty()) System.out.println("Заказов пока нет.");
        for (Order order : history) order.printOrderInfo();
    }
}
