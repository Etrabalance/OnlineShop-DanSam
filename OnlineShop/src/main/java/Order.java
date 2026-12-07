import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class Order {
    private final int orderId;
    private final int customerId;
    private final LocalDate date;
    private final List<OrderItem> items;
    private final BigDecimal totalPrice;
    private final String status;

    public Order(int orderId, int customerId, LocalDate date, List<OrderItem> items,
                 BigDecimal totalPrice, String status) {
        this.orderId = orderId;
        this.customerId = customerId;
        this.date = date;
        this.items = List.copyOf(items);
        this.totalPrice = totalPrice;
        this.status = status;
    }
    public int getOrderId() { return orderId; }
    public int getCustomerId() { return customerId; }
    public LocalDate getDate() { return date; }
    public List<OrderItem> getItems() { return items; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public String getStatus() { return status; }
    public void printOrderInfo() {
        System.out.println("Заказ №" + orderId + " | " + date + " | " + totalPrice + " тг. | " + status);
    }
}
