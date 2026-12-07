import java.math.BigDecimal;

// Снимок товара на момент покупки: изменения каталога не меняют историю.
public class OrderItem {
    private final int productId;
    private final String productName;
    private final int quantity;
    private final BigDecimal price;

    public OrderItem(int productId, String productName, int quantity, BigDecimal price) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.price = price;
    }
    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public BigDecimal getPrice() { return price; }
    public BigDecimal getTotal() { return price.multiply(BigDecimal.valueOf(quantity)); }
}
