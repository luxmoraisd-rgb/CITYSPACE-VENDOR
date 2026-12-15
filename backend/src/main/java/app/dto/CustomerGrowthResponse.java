
package app.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CustomerGrowthResponse {

    private Integer year;

    private List<MonthlyCustomerResponse> monthlyCustomers;

    private String week;

    private Long totalCustomers;
}
