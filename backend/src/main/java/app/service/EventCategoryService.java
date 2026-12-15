package app.service;

import java.util.List;

import app.dto.EventCategoryRequest;
import app.dto.EventCategoryResponse;

public interface EventCategoryService {

	EventCategoryResponse createCategory(EventCategoryRequest request);

	List<EventCategoryResponse> getCategoriesByVendor(String vendorId);

	EventCategoryResponse updateCategory(
	        String categoryId,
	        EventCategoryRequest request);

	String deleteCategory(String categoryId);
}