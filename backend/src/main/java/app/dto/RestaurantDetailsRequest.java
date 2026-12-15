package app.dto;

import java.util.List;
import lombok.Data;

@Data
public class RestaurantDetailsRequest {

    

    private List<String> cuisine;

    private List<String> facilities;
}