import java.util.List;

public interface ProductRepository {
    List<Product> findAll();
    void add(Product product);
    void update(Product product);
    void delete(int id);
    int addSampleProducts();
}
