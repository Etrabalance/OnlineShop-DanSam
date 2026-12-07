import java.util.List;

// Strategy: способ сортировки можно заменить, не меняя StoreService.
public interface ProductSortStrategy {
    void sort(List<Product> products);
}
