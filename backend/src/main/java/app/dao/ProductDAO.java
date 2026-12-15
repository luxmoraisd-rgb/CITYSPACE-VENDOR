
package app.dao;

import java.util.List;
import java.util.Optional;

import app.entity.Product;

public interface ProductDAO {

    int save(Product product);

    List<Product> findAll();

    Optional<Product> findByProductId(String productId);

    List<Product> findByVendorId(String vendorId);

    int update(Product product);

    int deleteByProductId(String productId);
}