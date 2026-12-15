package app.dto;

import java.util.List;
import lombok.Data;

@Data
public class CustomerAnalyticsResponse {

    private Long totalCustomers;
    private Double totalCustomersGrowth;

    private Long newCustomers;
    private Double newCustomersGrowth;

    private Long repeatCustomers;
    private Double repeatCustomersGrowth;

    private Double retentionRate;
    private Double retentionGrowth;

    private List<CustomerGrowthResponse> growthStats;
}