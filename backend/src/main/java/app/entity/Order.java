
package app.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "store_orders")
public class Order {

    @Id
    private String orderId;
    private String vendorId;
    private String customerName;
    private Integer itemCount;
    private LocalDate orderDate;
    private BigDecimal amount;
    private String status;
    private LocalDateTime createdAt;
}
