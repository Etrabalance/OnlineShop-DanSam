import java.util.Comparator;
import java.util.List;

public class SortByName implements ProductSortStrategy {
    @Override
    public void sort(List<Product> products) {
        products.sort(Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER));
    }
}
