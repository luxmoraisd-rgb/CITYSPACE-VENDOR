
package app.dao;

import java.util.List;

import app.dto.DiningCategoryResponse;

public interface DiningCategoryDao {

    // 1. CREATE CATEGORY
    int createCategory(
            String categoryId,
            String vendorId,
            String parentCategory,
            String name,
            String description,
            String location,
            String image,
            String status);

    // 2. GET LAST CATEGORY ID
    String getLastCategoryId();

    // 3. GET CATEGORY BY ID
    DiningCategoryResponse getCategoryById(String categoryId);

    // 4. GET CATEGORY BY ID AND VENDOR
    DiningCategoryResponse getCategoryByIdAndVendor(
            String categoryId,
            String vendorId);

    // 5. GET CATEGORIES BY VENDOR
    List<DiningCategoryResponse> getCategoriesByVendor(
            String vendorId);

    // 6. GET ALL CATEGORIES
    List<DiningCategoryResponse> getAllCategories();

    // 7. UPDATE CATEGORY
    int updateCategory(
            String categoryId,
            String vendorId,
            String name,
            String description,
            String location,
            String image,
            String status);

    // 8. DELETE CATEGORY
    int deleteCategory(String categoryId);
}

