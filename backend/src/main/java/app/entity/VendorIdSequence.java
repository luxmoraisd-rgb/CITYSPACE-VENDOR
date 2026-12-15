
package app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "vendor_id_sequence")
@IdClass(VendorIdSequenceId.class)
public class VendorIdSequence {

    @Id
    @Column(name = "vendor_id")
    private String vendorId;

    @Id
    @Column(name = "entity_type")
    private String entityType;

    @Column(name = "current_value")
    private Integer currentValue;
}
