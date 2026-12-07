import java.math.BigDecimal;

public class Product {
    private final int id;
    private final String name;
    private final BigDecimal price;
    private final int stockQuantity;
    private final String category;

    public Product(int id, String name, BigDecimal price, int stockQuantity, String category) {
        this.id = id;
        this.name = name;
        this.price = Money.valid(price);
        this.stockQuantity = stockQuantity;
        this.category = category;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public int getStockQuantity() { return stockQuantity; }
    public String getCategory() { return category; }

    public void printProductInfo() {
        System.out.println(id + ". " + name + " | " + price + " тг. | Остаток: " + stockQuantity);
    }
}
