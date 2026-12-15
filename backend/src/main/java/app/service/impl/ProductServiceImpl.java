package app.service.impl;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import app.dao.ProductDAO;
import app.entity.Product;
import app.service.CloudinaryImageDeleteService;
import app.service.ProductService;

import app.util.CloudinaryImageUtil;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private static final Logger logger = LoggerFactory.getLogger(ProductServiceImpl.class);

    private final ProductDAO productDAO;
   
    private final CloudinaryImageUtil cloudinaryImageUtil;
    private final CloudinaryImageDeleteService cloudinaryImageDeleteService;

    @Override
    public int saveProduct(Product product) {
        if (StringUtils.hasText(product.getProductImage())) {
            String vendorSegment = StringUtils.hasText(product.getVendorId())
                    ? product.getVendorId().trim()
                    : "common";
            product.setProductImage(cloudinaryImageUtil.uploadIfDataUrl(
                    product.getProductImage(),
                    "cityspace/stores/" + vendorSegment + "/products"
            ));
        }

        int result = productDAO.save(product);
        
        return result;
    }

    @Override
    public List<Product> getAllProducts() {
        List<Product> products = productDAO.findAll();
        products.forEach(this::signImage);
        return products;
    }

    @Override
    public Optional<Product> getProductById(String productId) {
        Optional<Product> product = productDAO.findByProductId(productId);
        product.ifPresent(this::signImage);
        return product;
    }

    @Override
    public List<Product> getProductsByVendorId(String vendorId) {
        List<Product> products = productDAO.findByVendorId(vendorId);
        products.forEach(this::signImage);
        return products;
    }

    @Override
    public int updateProduct(Product product) {
        if (StringUtils.hasText(product.getProductImage())) {
            String vendorSegment = StringUtils.hasText(product.getVendorId())
                    ? product.getVendorId().trim()
                    : "common";
            product.setProductImage(cloudinaryImageUtil.uploadIfDataUrl(
                    product.getProductImage(),
                    "cityspace/stores/" + vendorSegment + "/products"
            ));
        }

        int result = productDAO.update(product);
        
        return result;
    }

    @Override
    public int deleteProduct(String productId) {
        Optional<Product> existing = productDAO.findByProductId(productId);
        int result = productDAO.deleteByProductId(productId);
        if (result > 0) {
            
            existing.map(Product::getProductImage)
                    .filter(StringUtils::hasText)
                    .ifPresent(url -> {
                        try {
                            cloudinaryImageDeleteService.deleteFile(url);
                        } catch (Exception ex) {
                            logger.warn("Failed to delete Cloudinary product image {}: {}", url, ex.getMessage());
                        }
                    });
        }
        return result;
    }

    private void signImage(Product product) {
        if (product != null && StringUtils.hasText(product.getProductImage())) {
            product.setProductImage(cloudinaryImageUtil.toSignedUrl(product.getProductImage()));
        }
    }
}
