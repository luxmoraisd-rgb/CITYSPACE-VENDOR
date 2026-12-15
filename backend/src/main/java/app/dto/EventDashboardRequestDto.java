package app.dto;

import java.util.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.*;
@Data @NoArgsConstructor @AllArgsConstructor
public class EventDashboardRequestDto {
    private String section;
    private String action;
    private String eventId;
    private String recordId;
    private Map<String,Object> data;
}
