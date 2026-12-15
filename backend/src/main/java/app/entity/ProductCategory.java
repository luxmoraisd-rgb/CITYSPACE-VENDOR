
package app.entity;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ProductCategory {

    private String categoryId;
    private String vendorId;
    private String categoryName;
    private String description;
    private String location;
    private String image;
    private String status;
    private LocalDateTime createdAt;
}