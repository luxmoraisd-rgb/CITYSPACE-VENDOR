package app.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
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