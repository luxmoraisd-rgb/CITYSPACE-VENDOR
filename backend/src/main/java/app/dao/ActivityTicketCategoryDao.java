package app.dao;

import java.util.List;

import app.dto.ActivityTicketCategoryRequest;
import app.dto.ActivityTicketCategoryResponse;

public interface ActivityTicketCategoryDao {

    List<ActivityTicketCategoryResponse> getAllTicketCategories();

    List<ActivityTicketCategoryResponse> getTicketCategoriesByActivityId(
            String activityId);

    ActivityTicketCategoryResponse getTicketCategoryById(String id);

    void createTicketCategory(
            String id, ActivityTicketCategoryRequest request);

    boolean updateTicketCategory(
            String id, ActivityTicketCategoryRequest request);

    boolean deleteTicketCategory(String id);
}