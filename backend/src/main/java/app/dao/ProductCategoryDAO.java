
package app.dao;

import java.util.List;
import java.util.Optional;

import app.entity.ProductCategory;

public interface ProductCategoryDAO {

    int save(ProductCategory category);

    List<ProductCategory> findAll();

    Optional<ProductCategory> findByCategoryId(String categoryId);

    List<ProductCategory> findByVendorId(String vendorId);

    int update(ProductCategory category);

    int deleteByCategoryId(String categoryId);
}