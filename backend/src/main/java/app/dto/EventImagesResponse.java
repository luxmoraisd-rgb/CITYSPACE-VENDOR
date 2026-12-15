package app.dto;

import java.util.List;
import lombok.Data;

@Data
public class EventImagesResponse {

    private String eventId;

    private String vendorId;

    private List<String> eventImages;
}