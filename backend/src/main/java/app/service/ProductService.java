
package app.service;

import java.util.List;
import java.util.Optional;

import app.entity.Product;

public interface ProductService {

    int saveProduct(Product product);

    List<Product> getAllProducts();

    Optional<Product> getProductById(String productId);

    List<Product> getProductsByVendorId(String vendorId);

    int updateProduct(Product product);

    int deleteProduct(String productId);
}