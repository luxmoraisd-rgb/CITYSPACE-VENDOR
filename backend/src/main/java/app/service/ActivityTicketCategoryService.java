package app.service;

import java.util.List;

import app.dto.ActivityTicketCategoryRequest;
import app.dto.ActivityTicketCategoryResponse;

public interface ActivityTicketCategoryService {

    List<ActivityTicketCategoryResponse> getAllTicketCategories();

    List<ActivityTicketCategoryResponse> getTicketCategoriesByActivityId(
            String activityId);

    ActivityTicketCategoryResponse createTicketCategory(
            ActivityTicketCategoryRequest request);

    ActivityTicketCategoryResponse updateTicketCategory(
            String id, ActivityTicketCategoryRequest request);

    boolean deleteTicketCategory(String id);
}