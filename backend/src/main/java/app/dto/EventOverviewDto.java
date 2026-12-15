package app.dto;

import java.util.List;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EventOverviewDto {
    private Long totalBookings;
    private Long eventCategories;
    private Long totalCapacity;
    private String operatingHours;
    private List<WeeklyTicketSalesDto> weeklyTicketSales;

}
