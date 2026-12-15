package app.entity;

import java.io.Serializable;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class VendorIdSequenceId implements Serializable {

    private String vendorId;
    private String entityType;
}
