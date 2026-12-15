
package app.controller;

import app.dto.ApiResponse;
import app.dto.EmailOtpRequest;
import app.dto.VendorProfileRequest;
import app.service.VendorProfileService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/vendors/profile")
@CrossOrigin(originPatterns = "*")
public class VendorProfileController {

    private final VendorProfileService vendorProfileService;

    public VendorProfileController(VendorProfileService vendorProfileService) {
        this.vendorProfileService = vendorProfileService;
    }

    // STEP 1: SEND OTP
    @PostMapping("/send-otp")
    public ResponseEntity<ApiResponse> sendOtp(
            @Valid @RequestBody VendorProfileRequest request) {

        vendorProfileService.sendOtp(request);

        return ResponseEntity.ok(
                ApiResponse.success("OTP sent successfully", null)
        );
    }

    // STEP 2: VERIFY OTP
    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse> verifyOtp(
            @Valid @RequestBody EmailOtpRequest request) {

        vendorProfileService.verifyOtp(request);

        return ResponseEntity.ok(
                ApiResponse.success("Email verified successfully", null)
        );
    }

 // STEP 3: SAVE VENDOR PROFILE
    @PostMapping("/save")
    public ResponseEntity<ApiResponse> saveProfile(
            @RequestBody Map<String, String> request) {

        String vendorId = request.get("vendorId");
        String email = request.get("email");

        vendorProfileService.saveProfile(vendorId, email);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Vendor profile saved successfully",
                        Map.of("vendorId", vendorId)
                )
        );
    }
}
