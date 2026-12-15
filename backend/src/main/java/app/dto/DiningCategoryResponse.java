
package app.dto;

import lombok.Data;

@Data
public class DiningCategoryResponse {

    private String categoryId;

    private String vendorId;

    private String name;

    private String description;

    private String location;

    private String image;

    private String status;
}
