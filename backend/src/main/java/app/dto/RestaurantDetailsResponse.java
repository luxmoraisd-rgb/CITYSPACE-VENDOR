
package app.dto;

import java.util.List;

import lombok.Data;

@Data
public class RestaurantDetailsResponse {

    private String detailsId;

    private String vendorId;

    private List<String> cuisine;

    private List<String> facilities;
}
