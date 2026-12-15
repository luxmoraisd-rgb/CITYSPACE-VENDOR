
package app.dto;

import java.util.List;

import lombok.Data;

@Data
public class MenuImagesResponse {

    private String vendorId;

    private List<String> menuImages;
}
