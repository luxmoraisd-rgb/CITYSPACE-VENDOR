package app.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class VendorRegistrationRequest {

    // Vendor Username
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must contain 3 to 50 characters")
    @Pattern(
        regexp = "^[a-zA-Z0-9_]+$",
        message = "Username can contain only letters, numbers and underscore"
    )
    private String username;


    // Vendor Email
    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    @Size(max = 254, message = "Email cannot exceed 254 characters")
    private String email;


    // Country Code
    @Size(max = 5, message = "Country code cannot exceed 5 characters")
    private String countryCode;


    @Pattern(
    	    regexp = "^$|^[0-9]{7,15}$",
    	    message = "Please provide a valid mobile number"
    	)
    	private String mobileNumber;


 // Password
 @NotBlank(message = "Password is required")
 @Size(
     min = 8,
     max = 22,
     message = "Password must contain 8 to 22 characters"
 )
 @Pattern(
     regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,22}$",
     message = "Password must contain uppercase, lowercase, number and special character"
 )
 private String password;


    // Confirm Password
    @NotBlank(message = "Confirm password is required")
    private String confirmPassword;


    // Custom validation group for optional mobile number
    public interface MobileNumberValidation {
    }

}