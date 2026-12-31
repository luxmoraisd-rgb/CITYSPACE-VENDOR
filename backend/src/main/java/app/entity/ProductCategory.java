
package app.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "product_categories")
public class ProductCategory {

    @Id
    private String categoryId;
    private String vendorId;
    private String categoryName;
    private String description;
    private String location;
    private String image;
    private String status;
    private LocalDateTime createdAt;
}