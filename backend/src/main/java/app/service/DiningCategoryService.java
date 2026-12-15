package app.service;

import java.util.List;

import app.dto.DiningCategoryRequest;
import app.dto.DiningCategoryResponse;

public interface DiningCategoryService {
	DiningCategoryResponse createCategory(
            DiningCategoryRequest request);

    List<DiningCategoryResponse> getCategoriesByVendor(
            String vendorId);

    DiningCategoryResponse updateCategory(
            String categoryId,
            DiningCategoryRequest request);

    String deleteCategory(String categoryId);
}
