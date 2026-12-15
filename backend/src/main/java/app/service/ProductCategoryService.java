package app.service;

import java.util.List;
import java.util.Optional;

import app.entity.ProductCategory;

public interface ProductCategoryService {

    int saveCategory(ProductCategory category);

    List<ProductCategory> getAllCategories();

    Optional<ProductCategory> getCategoryById(String categoryId);

    List<ProductCategory> getCategoriesByVendorId(String vendorId);

    int updateCategory(ProductCategory category);

    int deleteCategory(String categoryId);
}