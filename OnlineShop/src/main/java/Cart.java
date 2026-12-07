import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Cart {
    // Ключ Map — ID товара: повторное добавление увеличивает количество.
    private final Map<Integer, CartItem> items = new LinkedHashMap<>();

    public void addProduct(Product product) {
        CartItem old = items.get(product.getId());
        int quantity = old == null ? 1 : old.getQuantity() + 1;
        setQuantity(product, quantity);
    }

    private void setQuantity(Product product, int quantity) {
        if (quantity < 1 || quantity > product.getStockQuantity()) {
            throw new CustomException("Недостаточно товара «" + product.getName() + "» на складе.");
        }
        items.put(product.getId(), new CartItem(product, quantity));
    }

    public void changeQuantity(int productId, int quantity) {
        CartItem item = items.get(productId);
        if (item == null) throw new CustomException("Товара уже нет в корзине.");
        setQuantity(item.getProduct(), quantity);
    }

    public void removeProduct(int productId) { items.remove(productId); }
    public List<CartItem> getItems() { return new ArrayList<>(items.values()); }
    public boolean isEmpty() { return items.isEmpty(); }
    public void clearCart() { items.clear(); }

    public BigDecimal getTotalPrice() {
        BigDecimal total = new BigDecimal("0.00");
        for (CartItem item : items.values()) total = total.add(item.getTotal());
        return total;
    }

    public void printCart() {
        for (CartItem item : items.values()) {
            System.out.println(item.getProduct().getName() + " x " + item.getQuantity() + " = " + item.getTotal());
        }
        System.out.println("Итого: " + getTotalPrice() + " тг.");
    }
}
