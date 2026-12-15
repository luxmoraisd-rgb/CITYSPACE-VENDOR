
package app.entity;

import java.time.LocalDateTime;
import java.time.LocalTime;

import lombok.Data;

@Data
public class StoreHours {

    private Long id;
    private String vendorId;
    private String dayOfWeek;
    private LocalTime openingTime;
    private LocalTime closingTime;
    private boolean closed;
    private LocalDateTime updatedAt;
}