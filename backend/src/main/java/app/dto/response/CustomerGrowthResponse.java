package app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerGrowthResponse {
    private String period;
    private Integer totalCustomers;
    private Integer newCustomers;
    private Integer repeatCustomers;
    private Integer previousCustomers;
    private Double retentionRate;
    private Double growthRate;
}
