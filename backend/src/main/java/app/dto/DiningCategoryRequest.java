
package app.dto;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class DiningCategoryRequest {

    private String categoryId;

    @NotBlank(message = "Vendor ID is required")
    private String vendorId;

    @NotBlank(message = "Category name is required")
    private String name;

    private String description;

    @Pattern(
            regexp = "^(Mumbai|Delhi|Bengaluru|Hyderabad|Ahmedabad|Chennai|Kolkata|Pune|Jaipur|Surat|Lucknow|Kochi)$",
            message = "Please select a valid location")
    private String location;

    private MultipartFile image;

    private String status;
}
