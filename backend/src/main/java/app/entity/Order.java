
package app.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;

@Data
public class Order {

    private String orderId;
    private String vendorId;
    private String customerName;
    private Integer itemCount;
    private LocalDate orderDate;
    private BigDecimal amount;
    private String status;
    private LocalDateTime createdAt;
}
