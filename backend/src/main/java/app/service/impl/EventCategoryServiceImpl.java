package app.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import app.dao.EventCategoryDao;
import app.dto.EventCategoryRequest;
import app.dto.EventCategoryResponse;
import app.exception.BadRequestException;
import app.exception.DatabaseOperationException;
import app.exception.DuplicateResourceException;
import app.exception.ResourceNotFoundException;
import app.service.CloudinaryImageDeleteService;
import app.service.EventCategoryService;
import app.util.CloudinaryImageUtil;

@Service
public class EventCategoryServiceImpl implements EventCategoryService {

    private static final Logger logger = LoggerFactory.getLogger(EventCategoryServiceImpl.class);

    @Autowired
    private EventCategoryDao eventCategoryDao;

    @Autowired
    private CloudinaryImageUtil cloudinaryImageUtil;

    @Autowired
    private CloudinaryImageDeleteService cloudinaryImageDeleteService;

    private static final String PARENT_CATEGORY = "Events";

    // ==========================================
    // 1. CREATE EVENT CATEGORY
    // ==========================================

    @Override
    @Transactional
    public EventCategoryResponse createCategory(
            EventCategoryRequest request) {

        validateCreateRequest(request);

        try {

            String categoryId = generateCategoryId();

            String vendorId = request.getVendorId().trim();

            String name = request.getName().trim();

            String description = request.getDescription();

            String location = request.getLocation();

            String image = storeImage(
                    request.getImage(), categoryId);

            String status = request.getStatus();

            if (status == null || status.isBlank()) {
                status = "ACTIVE";
            } else {
                status = status.trim();
            }

            int inserted = eventCategoryDao.createCategory(
                    categoryId,
                    vendorId,
                    PARENT_CATEGORY,
                    name,
                    description,
                    location,
                    image,
                    status
            );

            if (inserted == 0) {
                throw new DatabaseOperationException(
                        "Unable to create event category", null);
            }

            return buildResponse(
                    categoryId,
                    vendorId,
                    name,
                    description,
                    location,
                    image,
                    status
            );

        } catch (DuplicateKeyException e) {

            throw new DuplicateResourceException(
                    "Event category ID already exists", e);

        } catch (DataAccessException e) {

            throw new DatabaseOperationException(
                    "Database error while creating event category", e);
        }
    }

    // ==========================================
    // 2. GET CATEGORIES BY VENDOR
    // ==========================================

    @Override
    public List<EventCategoryResponse> getCategoriesByVendor(
            String vendorId) {

        if (vendorId == null || vendorId.isBlank()) {
            throw new BadRequestException("Vendor ID is required");
        }

        try {

            List<EventCategoryResponse> categories =
                    eventCategoryDao.getCategoriesByVendor(vendorId.trim());
            categories.forEach(cat -> {
                if (cat != null && StringUtils.hasText(cat.getImage())) {
                    cat.setImage(cloudinaryImageUtil.toSignedUrl(cat.getImage()));
                }
            });
            return categories;

        } catch (DataAccessException e) {

            throw new DatabaseOperationException(
                    "Database error while retrieving event categories", e);
        }
    }

    // ==========================================
    // 3. UPDATE EVENT CATEGORY
    // ==========================================

    @Override
    @Transactional
    public EventCategoryResponse updateCategory(
            String categoryId,
            EventCategoryRequest request) {

        if (categoryId == null || categoryId.isBlank()) {
            throw new BadRequestException("Category ID is required");
        }

        if (request == null) {
            throw new BadRequestException("Category request is required");
        }

        if (request.getVendorId() == null
                || request.getVendorId().isBlank()) {

            throw new BadRequestException("Vendor ID is required");
        }

        if (request.getName() == null
                || request.getName().isBlank()) {

            throw new BadRequestException("Category name is required");
        }

        try {

            String vendorId = request.getVendorId().trim();

            EventCategoryResponse existingCategory =
                    eventCategoryDao.getCategoryByIdAndVendor(
                            categoryId,
                            vendorId
                    );

            if (existingCategory == null) {
                throw new ResourceNotFoundException(
                        "Event category not found for this vendor");
            }

            String name = request.getName().trim();

            String description = request.getDescription();

            String location = request.getLocation();

            // Retain existing image if no new image is uploaded.
            String image = existingCategory.getImage();

            if (request.getImage() != null
                    && !request.getImage().isEmpty()) {

                image = storeImage(
                        request.getImage(), categoryId);
            }

            String status = request.getStatus();

            if (status == null || status.isBlank()) {
                status = existingCategory.getStatus();
            } else {
                status = status.trim();
            }

            int updated = eventCategoryDao.updateCategory(
                    categoryId,
                    vendorId,
                    name,
                    description,
                    location,
                    image,
                    status
            );

            if (updated == 0) {
                throw new ResourceNotFoundException(
                        "Event category could not be updated");
            }

            return buildResponse(
                    categoryId,
                    vendorId,
                    name,
                    description,
                    location,
                    image,
                    status
            );

        } catch (DuplicateKeyException e) {

            throw new DuplicateResourceException(
                    "Event category already exists", e);

        } catch (DataAccessException e) {

            throw new DatabaseOperationException(
                    "Database error while updating event category", e);
        }
    }

    // ==========================================
    // 4. DELETE EVENT CATEGORY
    // ==========================================

    @Override
    @Transactional
    public String deleteCategory(String categoryId) {

        if (categoryId == null || categoryId.isBlank()) {
            throw new BadRequestException("Category ID is required");
        }

        try {

            EventCategoryResponse existingCategory =
                    eventCategoryDao.getCategoryById(categoryId);

            if (existingCategory == null) {
                throw new ResourceNotFoundException(
                        "Event category not found");
            }

            int deleted = eventCategoryDao.deleteCategory(categoryId);

            if (deleted == 0) {
                throw new ResourceNotFoundException(
                        "Event category not found or already deleted");
            }

            if (StringUtils.hasText(existingCategory.getImage())) {
                try {
                    cloudinaryImageDeleteService.deleteFile(existingCategory.getImage());
                } catch (Exception ex) {
                    logger.warn("Failed to delete Cloudinary event category image {}: {}",
                            existingCategory.getImage(), ex.getMessage());
                }
            }

            return "Event category deleted successfully";

        } catch (DataAccessException e) {

            throw new DatabaseOperationException(
                    "Database error while deleting event category", e);
        }
    }

    // ==========================================
    // 5. GENERATE EVENT CATEGORY ID
    // ==========================================

    private String generateCategoryId() {

        String lastCategoryId =
                eventCategoryDao.getLastEventCategoryId();

        int nextNumber = 1;

        if (lastCategoryId != null && !lastCategoryId.isBlank()) {

            if (!lastCategoryId.matches("CSEVC\\d+")) {

                throw new DatabaseOperationException(
                        "Invalid existing event category ID: "
                                + lastCategoryId,
                        null);
            }

            try {

                nextNumber = Integer.parseInt(
                        lastCategoryId.substring(5)) + 1;

            } catch (NumberFormatException e) {

                throw new DatabaseOperationException(
                        "Unable to generate the next event category ID", e);
            }
        }

        return String.format("CSEVC%03d", nextNumber);
    }

    // ==========================================
    // 6. UPLOAD EVENT CATEGORY IMAGE
    // ==========================================

    private String storeImage(
            MultipartFile imageFile,
            String categoryId) {

        try {

            return cloudinaryImageUtil.storeFiles(
                    "cityspace/events/categories/" + categoryId,
                    new MultipartFile[]{imageFile}
            ).get(0);

        } catch (IllegalArgumentException e) {

            throw new BadRequestException(e.getMessage());

        } catch (IllegalStateException e) {

            throw new DatabaseOperationException(
                    "Unable to upload event category image to Cloudinary", e);
        }
    }

    // ==========================================
    // 7. VALIDATE CREATE REQUEST
    // ==========================================

    private void validateCreateRequest(EventCategoryRequest request) {

        if (request == null) {
            throw new BadRequestException("Category request is required");
        }

        if (request.getVendorId() == null
                || request.getVendorId().isBlank()) {

            throw new BadRequestException("Vendor ID is required");
        }

        if (request.getName() == null || request.getName().isBlank()) {
            throw new BadRequestException("Category name is required");
        }

        if (request.getImage() == null || request.getImage().isEmpty()) {
            throw new BadRequestException(
                    "Event category image is required");
        }
    }

    // ==========================================
    // 8. BUILD CATEGORY RESPONSE
    // ==========================================

    private EventCategoryResponse buildResponse(
            String categoryId,
            String vendorId,
            String name,
            String description,
            String location,
            String image,
            String status) {

        EventCategoryResponse response =
                new EventCategoryResponse();

        response.setCategoryId(categoryId);
        response.setVendorId(vendorId);
        response.setName(name);
        response.setDescription(description);
        response.setLocation(location);
        response.setImage(cloudinaryImageUtil.toSignedUrl(image));
        response.setStatus(status);

        return response;
    }
}

