package app.service.impl;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.ActivityTicketCategoryDao;
import app.dto.ActivityTicketCategoryRequest;
import app.dto.ActivityTicketCategoryResponse;
import app.service.ActivityTicketCategoryService;

@Service
public class ActivityTicketCategoryServiceImpl
        implements ActivityTicketCategoryService {

    private final ActivityTicketCategoryDao dao;

    public ActivityTicketCategoryServiceImpl(
            ActivityTicketCategoryDao dao) {

        this.dao = dao;
    }

    @Override
    public List<ActivityTicketCategoryResponse> getAllTicketCategories() {

        return dao.getAllTicketCategories();
    }

    @Override
    public List<ActivityTicketCategoryResponse>
            getTicketCategoriesByActivityId(String activityId) {

        return dao.getTicketCategoriesByActivityId(activityId);
    }

    @Override
    @Transactional
    public ActivityTicketCategoryResponse createTicketCategory(
            ActivityTicketCategoryRequest request) {

        String id = UUID.randomUUID().toString();

        dao.createTicketCategory(id, request);

        return dao.getTicketCategoryById(id);
    }

    @Override
    @Transactional
    public ActivityTicketCategoryResponse updateTicketCategory(
            String id, ActivityTicketCategoryRequest request) {

        if (!dao.updateTicketCategory(id, request)) {
            throw new IllegalArgumentException(
                    "Activity ticket category not found: " + id);
        }

        return dao.getTicketCategoryById(id);
    }

    @Override
    @Transactional
    public boolean deleteTicketCategory(String id) {

        return dao.deleteTicketCategory(id);
    }
}