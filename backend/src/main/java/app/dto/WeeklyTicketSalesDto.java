package app.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeeklyTicketSalesDto {
    private String bookingDate;
    private String day;
    private Long ticketsSold;

}
