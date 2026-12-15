
package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class Product {

    private String productId;
    private String vendorId;
    private String productName;
    private String brand;
    private String sku;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private int stockQuantity;
    private int reorderLevel;
    private String stockStatus;
    private String subcategory;
    private String description;
    private String tags;
    private String productImage;
    private String productLocation;
    private LocalDateTime createdAt;
}