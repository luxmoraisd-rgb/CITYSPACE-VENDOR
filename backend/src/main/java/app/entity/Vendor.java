package app.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "vendors")
@Data
public class Vendor {
	    @Id
	    private String vendorId;
	    private String firstName;
	    private String lastName;
	    private String vendorName;
	    private String vendorEmail;
	    private String status;
}