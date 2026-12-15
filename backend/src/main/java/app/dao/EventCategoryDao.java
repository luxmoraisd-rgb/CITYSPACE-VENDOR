package app.dao;

import java.util.List;

import app.dto.EventCategoryResponse;

public interface EventCategoryDao {

    int createCategory(
            String categoryId,
            String vendorId,
            String parentCategory,
            String name,
            String description,
            String location,
            String image,
            String status);

    String getLastEventCategoryId();

    EventCategoryResponse getCategoryById(String categoryId);

    EventCategoryResponse getCategoryByIdAndVendor(
            String categoryId,
            String vendorId);

    List<EventCategoryResponse> getCategoriesByVendor(String vendorId);

    int updateCategory(
            String categoryId,
            String vendorId,
            String name,
            String description,
            String location,
            String image,
            String status);

    int deleteCategory(String categoryId);
}
