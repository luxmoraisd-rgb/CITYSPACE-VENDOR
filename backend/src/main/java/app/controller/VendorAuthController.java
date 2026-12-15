package app.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import app.dto.request.VendorRegistrationRequest;
import app.dto.request.VendorOtpVerificationRequest;
import app.dto.request.VendorOtpResendRequest;
import app.dto.request.VendorLoginRequest;
import app.dto.request.VendorGoogleLoginRequest;
import app.dto.request.VendorResetPasswordRequest;
import app.dto.request.VendorForgotPasswordRequest;

import app.dto.response.VendorRegistrationResponse;
import app.dto.response.VendorLoginResponse;
import app.dto.response.VendorOtpResponse;
import app.dto.response.VendorProfileResponse;
import app.dto.response.VendorPasswordResetResponse;

import app.service.VendorAuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/vendor/auth")
@Validated
@CrossOrigin
public class VendorAuthController {

    @Autowired
    private VendorAuthService vendorAuthService;

    // ==========================================
    // VENDOR REGISTRATION
    // ==========================================

    @PostMapping("/register")
    public ResponseEntity<VendorRegistrationResponse> registerVendor(
            @Valid @RequestBody VendorRegistrationRequest request) {

        VendorRegistrationResponse response =
                vendorAuthService.registerVendor(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // ==========================================
    // EMAIL OTP VERIFICATION
    // ==========================================

    @PostMapping("/verify-otp")
    public ResponseEntity<VendorOtpResponse> verifyOtp(
            @Valid @RequestBody VendorOtpVerificationRequest request) {

        VendorOtpResponse response =
                vendorAuthService.verifyOtp(request);

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // RESEND EMAIL OTP
    // ==========================================

    @PostMapping("/resend-otp")
    public ResponseEntity<VendorOtpResponse> resendOtp(
            @Valid @RequestBody VendorOtpResendRequest request) {

        VendorOtpResponse response =
                vendorAuthService.resendOtp(request);

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // VENDOR LOGIN
    // ==========================================

    @PostMapping("/login")
    public ResponseEntity<VendorLoginResponse> loginVendor(
            @Valid @RequestBody VendorLoginRequest request) {

        VendorLoginResponse response =
                vendorAuthService.loginVendor(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify-login-otp")
    public ResponseEntity<VendorLoginResponse> verifyLoginOtp(
            @Valid @RequestBody VendorOtpVerificationRequest request) {

        VendorLoginResponse response =
                vendorAuthService.verifyLoginOtp(request);

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // GOOGLE LOGIN
    // ==========================================

    @PostMapping("/google-login")
    public ResponseEntity<VendorLoginResponse> loginWithGoogle(
            @Valid @RequestBody VendorGoogleLoginRequest request) {

        VendorLoginResponse response =
                vendorAuthService.loginWithGoogle(request);

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // GET VENDOR PROFILE
    // ==========================================

    @GetMapping("/profile/{vendorId}")
    public ResponseEntity<VendorProfileResponse> getVendorProfile(
            @PathVariable String vendorId) {

        VendorProfileResponse response =
                vendorAuthService.getVendorProfile(vendorId);

        return ResponseEntity.ok(response);
    }


    // ==========================================
    // FORGOT PASSWORD
    // ==========================================

    @PostMapping("/forgot-password")
    public ResponseEntity<VendorPasswordResetResponse> forgotPassword(
            @RequestBody(required = false) VendorForgotPasswordRequest request,
            @RequestParam(required = false) String email) {

        String targetEmail = (request != null && request.getEmail() != null && !request.getEmail().isBlank())
                ? request.getEmail()
                : email;

        if (targetEmail == null || targetEmail.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        VendorPasswordResetResponse response =
                vendorAuthService.forgotPassword(targetEmail);

        return ResponseEntity.ok(response);
    }

    // ==========================================
    // RESET PASSWORD
    // ==========================================

    @PostMapping("/reset-password")
    public ResponseEntity<VendorPasswordResetResponse> resetPassword(
            @Valid @RequestBody VendorResetPasswordRequest request) {

        VendorPasswordResetResponse response =
                vendorAuthService.resetPassword(request);

        return ResponseEntity.ok(response);
    }
}
