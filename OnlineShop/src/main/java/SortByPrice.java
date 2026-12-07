import java.util.Comparator;
import java.util.List;

public class SortByPrice implements ProductSortStrategy {
    @Override
    public void sort(List<Product> products) {
        products.sort(Comparator.comparing(Product::getPrice).thenComparing(Product::getName));
    }
}
