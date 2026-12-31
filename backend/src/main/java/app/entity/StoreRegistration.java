
package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
@Entity
@Table(name = "vendor_store_details")
public class StoreRegistration {

    private String categoryId;
    @Id
    private String vendorId;

    // Primary contact

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name cannot exceed 100 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name cannot exceed 100 characters")
    private String lastName;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must contain exactly 10 digits")
    private String phoneNumber;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    private String email;

    // Business details

    @NotBlank(message = "Store name is required")
    @Size(max = 200, message = "Store name cannot exceed 200 characters")
    private String storeName;

    private String businessType;
    private String storeDescription;

    // Store category

    private String storeCategory;
    private String mainCategory;

    // Store policies

    private String orderProcessingTime;
    private String returnPolicy;
    private String returnWindow;
    private String cancellationPolicy;
    private String giftWrapping;

    // Store location

    private String streetAddress;
    private String addressType;
    private String city;
    private String area;
    private String state;

    @Pattern(regexp = "^[0-9]{6}$", message = "Postal code must contain exactly 6 digits")
    private String postalCode;

    private BigDecimal latitude;
    private BigDecimal longitude;

    // Store images

    private String storeLogo;

    private LocalDateTime createdAt;
}
