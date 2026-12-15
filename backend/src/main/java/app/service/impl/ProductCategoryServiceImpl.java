package app.service.impl;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import app.dao.ProductCategoryDAO;
import app.entity.ProductCategory;
import app.service.CloudinaryImageDeleteService;
import app.service.ProductCategoryService;

import app.util.CloudinaryImageUtil;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductCategoryServiceImpl implements ProductCategoryService {

    private static final Logger logger = LoggerFactory.getLogger(ProductCategoryServiceImpl.class);

    private final ProductCategoryDAO productCategoryDAO;
    
    private final CloudinaryImageUtil cloudinaryImageUtil;
    private final CloudinaryImageDeleteService cloudinaryImageDeleteService;

    @Override
    public int saveCategory(ProductCategory category) {
        if (StringUtils.hasText(category.getImage())) {
            String vendorSegment = StringUtils.hasText(category.getVendorId())
                    ? category.getVendorId().trim()
                    : "common";
            category.setImage(cloudinaryImageUtil.uploadIfDataUrl(
                    category.getImage(),
                    "cityspace/stores/" + vendorSegment + "/categories"
            ));
        }

        int result = productCategoryDAO.save(category);
       
        return result;
    }

    @Override
    public List<ProductCategory> getAllCategories() {
        List<ProductCategory> categories = productCategoryDAO.findAll();
        categories.forEach(this::signImage);
        return categories;
    }

    @Override
    public Optional<ProductCategory> getCategoryById(String categoryId) {
        Optional<ProductCategory> category = productCategoryDAO.findByCategoryId(categoryId);
        category.ifPresent(this::signImage);
        return category;
    }

    @Override
    public List<ProductCategory> getCategoriesByVendorId(String vendorId) {
        List<ProductCategory> categories = productCategoryDAO.findByVendorId(vendorId);
        categories.forEach(this::signImage);
        return categories;
    }

    @Override
    public int updateCategory(ProductCategory category) {
        if (StringUtils.hasText(category.getImage())) {
            String vendorSegment = StringUtils.hasText(category.getVendorId())
                    ? category.getVendorId().trim()
                    : "common";
            category.setImage(cloudinaryImageUtil.uploadIfDataUrl(
                    category.getImage(),
                    "cityspace/stores/" + vendorSegment + "/categories"
            ));
        }

        int result = productCategoryDAO.update(category);
        
        return result;
    }

    @Override
    public int deleteCategory(String categoryId) {
        Optional<ProductCategory> existing = productCategoryDAO.findByCategoryId(categoryId);
        int result = productCategoryDAO.deleteByCategoryId(categoryId);
        if (result > 0) {
            
            existing.map(ProductCategory::getImage)
                    .filter(StringUtils::hasText)
                    .ifPresent(url -> {
                        try {
                            cloudinaryImageDeleteService.deleteFile(url);
                        } catch (Exception ex) {
                            logger.warn("Failed to delete Cloudinary category image {}: {}", url, ex.getMessage());
                        }
                    });
        }
        return result;
    }

    private void signImage(ProductCategory category) {
        if (category != null && StringUtils.hasText(category.getImage())) {
            category.setImage(cloudinaryImageUtil.toSignedUrl(category.getImage()));
        }
    }
}
