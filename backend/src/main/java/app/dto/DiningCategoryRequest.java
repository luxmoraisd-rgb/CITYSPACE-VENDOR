
package app.dto;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DiningCategoryRequest {

    private String categoryId;

    @NotBlank(message = "Vendor ID is required")
    private String vendorId;

    @NotBlank(message = "Category name is required")
    private String name;

    private String description;

    private String location;

    private MultipartFile image;

    private String status;
}
