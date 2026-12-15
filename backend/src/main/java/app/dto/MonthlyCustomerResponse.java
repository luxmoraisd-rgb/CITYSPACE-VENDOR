package app.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MonthlyCustomerResponse {

    private String month;
    private Long totalCustomers;
}