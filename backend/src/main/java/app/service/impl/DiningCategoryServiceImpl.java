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

import app.dao.DiningCategoryDao;
import app.dto.DiningCategoryRequest;
import app.dto.DiningCategoryResponse;
import app.exception.BadRequestException;
import app.exception.DatabaseOperationException;
import app.exception.DuplicateResourceException;
import app.exception.ResourceNotFoundException;
import app.service.CloudinaryImageDeleteService;
import app.service.DiningCategoryService;
import app.util.CloudinaryImageUtil;

@Service
public class DiningCategoryServiceImpl implements DiningCategoryService {

    private static final Logger logger = LoggerFactory.getLogger(DiningCategoryServiceImpl.class);

    @Autowired
    private DiningCategoryDao diningCategoryDao;

    @Autowired
    private CloudinaryImageUtil cloudinaryImageUtil;

    @Autowired
    private CloudinaryImageDeleteService cloudinaryImageDeleteService;

   
    // 1. CREATE DINING CATEGORY
    

    @Override
    @Transactional
    public DiningCategoryResponse createCategory(
            DiningCategoryRequest request) {

        validateCreateRequest(request);

        try {

            String categoryId = generateCategoryId();

            String vendorId = request.getVendorId().trim();

            String parentCategory = "Dining";

            String name = request.getName().trim();

            String description = request.getDescription();

            String location = request.getLocation();

            String image = storeImage(request.getImage(), categoryId);

            String status = request.getStatus();

            if (status == null || status.isBlank()) {
                status = "ACTIVE";
            } else {
                status = status.trim();
            }

            int inserted = diningCategoryDao.createCategory(
                    categoryId,
                    vendorId,
                    parentCategory,
                    name,
                    description,
                    location,
                    image,
                    status
            );

            if (inserted == 0) {
                throw new DatabaseOperationException(
                        "Unable to create dining category", null);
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
                    "Dining category ID already exists", e);

        } catch (DataAccessException e) {

            throw new DatabaseOperationException(
                    "Database error while creating dining category", e);
        }
    }

   
    // 2. GET CATEGORIES BY VENDOR
    

    @Override
    public List<DiningCategoryResponse> getCategoriesByVendor(
            String vendorId) {

        if (vendorId == null || vendorId.isBlank()) {
            throw new BadRequestException("Vendor ID is required");
        }

        try {

            List<DiningCategoryResponse> categories =
                    diningCategoryDao.getCategoriesByVendor(vendorId.trim());
            categories.forEach(cat -> {
                if (cat != null && StringUtils.hasText(cat.getImage())) {
                    cat.setImage(cloudinaryImageUtil.toSignedUrl(cat.getImage()));
                }
            });
            return categories;

        } catch (DataAccessException e) {

            throw new DatabaseOperationException(
                    "Database error while retrieving dining categories", e);
        }
    }

   
    // 3. UPDATE DINING CATEGORY
  
    @Override
    @Transactional
    public DiningCategoryResponse updateCategory(
            String categoryId,
            DiningCategoryRequest request) {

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

        if (request.getName() == null || request.getName().isBlank()) {
            throw new BadRequestException("Category name is required");
        }

        try {

            String vendorId = request.getVendorId().trim();

            DiningCategoryResponse existingCategory =
                    diningCategoryDao.getCategoryByIdAndVendor(
                            categoryId,
                            vendorId
                    );

            if (existingCategory == null) {
                throw new ResourceNotFoundException(
                        "Dining category not found for this vendor");
            }

            String name = request.getName().trim();

            String description = request.getDescription();

            String location = request.getLocation();

            // Keep existing image when no new image is uploaded.
            String image = existingCategory.getImage();

            if (request.getImage() != null
                    && !request.getImage().isEmpty()) {

                image = storeImage(request.getImage(), categoryId);
            }

            String status = request.getStatus();

            if (status == null || status.isBlank()) {
                status = existingCategory.getStatus();
            } else {
                status = status.trim();
            }

            int updated = diningCategoryDao.updateCategory(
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
                        "Dining category could not be updated");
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
                    "Dining category already exists", e);

        } catch (DataAccessException e) {

            throw new DatabaseOperationException(
                    "Database error while updating dining category", e);
        }
    }

    
    // 4. DELETE DINING CATEGORY
    

    @Override
    @Transactional
    public String deleteCategory(String categoryId) {

        if (categoryId == null || categoryId.isBlank()) {
            throw new BadRequestException("Category ID is required");
        }

        try {

            DiningCategoryResponse existingCategory =
                    diningCategoryDao.getCategoryById(categoryId);

            if (existingCategory == null) {
                throw new ResourceNotFoundException(
                        "Dining category not found");
            }

            int deleted = diningCategoryDao.deleteCategory(categoryId);

            if (deleted == 0) {
                throw new ResourceNotFoundException(
                        "Dining category not found or already deleted");
            }

            if (StringUtils.hasText(existingCategory.getImage())) {
                try {
                    cloudinaryImageDeleteService.deleteFile(existingCategory.getImage());
                } catch (Exception ex) {
                    logger.warn("Failed to delete Cloudinary dining category image {}: {}",
                            existingCategory.getImage(), ex.getMessage());
                }
            }

            return "Dining category deleted successfully";

        } catch (DataAccessException e) {

            throw new DatabaseOperationException(
                    "Database error while deleting dining category", e);
        }
    }

    // ==========================================
    // 5. GENERATE CATEGORY ID
    // ==========================================

    private String generateCategoryId() {

        String lastCategoryId = diningCategoryDao.getLastCategoryId();

        int nextNumber = 1;

        if (lastCategoryId != null && !lastCategoryId.isBlank()) {

            if (!lastCategoryId.matches("CSCAT\\d+")) {

                throw new DatabaseOperationException(
                        "Invalid existing dining category ID: "
                                + lastCategoryId,
                        null);
            }

            try {

                nextNumber = Integer.parseInt(
                        lastCategoryId.substring(5)) + 1;

            } catch (NumberFormatException e) {

                throw new DatabaseOperationException(
                        "Unable to generate the next dining category ID", e);
            }
        }

        return String.format("CSCAT%03d", nextNumber);
    }

    // ==========================================
    // 6. UPLOAD CATEGORY IMAGE TO CLOUDINARY
    // ==========================================

    private String storeImage(
            MultipartFile imageFile,
            String categoryId) {

        try {

            return cloudinaryImageUtil.storeFiles(
                    "cityspace/dining/categories/" + categoryId,
                    new MultipartFile[]{imageFile}
            ).get(0);

        } catch (IllegalArgumentException e) {

            throw new BadRequestException(e.getMessage());

        }catch (IllegalStateException e) {
            e.printStackTrace();

            throw new DatabaseOperationException(
                    "Unable to upload dining category image: " + e.getMessage(), e);
        }
    }

    // ==========================================
    // 7. VALIDATE CREATE REQUEST
    // ==========================================

    private void validateCreateRequest(DiningCategoryRequest request) {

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
                    "Dining category image is required");
        }
    }

    // ==========================================
    // 8. BUILD CATEGORY RESPONSE
    // ==========================================

    private DiningCategoryResponse buildResponse(
            String categoryId,
            String vendorId,
            String name,
            String description,
            String location,
            String image,
            String status) {

        DiningCategoryResponse response = new DiningCategoryResponse();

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


