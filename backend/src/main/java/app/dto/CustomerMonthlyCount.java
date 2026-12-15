package app.dto;

import lombok.Data;

@Data
public class CustomerMonthlyCount {

    private Integer year;
    private Integer monthNumber;
    private Long totalCustomers;
}