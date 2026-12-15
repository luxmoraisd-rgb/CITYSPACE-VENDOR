package app.service;

import app.dto.request.VendorRegistrationRequest;
import app.dto.request.VendorResetPasswordRequest;
import app.dto.request.VendorLoginRequest;
import app.dto.request.VendorGoogleLoginRequest;
import app.dto.request.VendorOtpVerificationRequest;
import app.dto.request.VendorOtpResendRequest;

import app.dto.response.VendorRegistrationResponse;
import app.dto.response.VendorLoginResponse;
import app.dto.response.VendorProfileResponse;
import app.dto.response.VendorOtpResponse;
import app.dto.response.VendorPasswordResetResponse;

public interface VendorAuthService {

    // =====================================================
    // VENDOR REGISTRATION
    // =====================================================

    VendorRegistrationResponse registerVendor(
            VendorRegistrationRequest request);


    // =====================================================
    // EMAIL OTP VERIFICATION
    // =====================================================

    VendorOtpResponse verifyOtp(
            VendorOtpVerificationRequest request);


    // =====================================================
    // RESEND EMAIL OTP
    // =====================================================

    VendorOtpResponse resendOtp(
            VendorOtpResendRequest request);


    // =====================================================
    // VENDOR LOGIN
    // =====================================================

    VendorLoginResponse loginVendor(
            VendorLoginRequest request);

    VendorLoginResponse verifyLoginOtp(
            VendorOtpVerificationRequest request);


    // =====================================================
    // GOOGLE LOGIN
    // =====================================================

    VendorLoginResponse loginWithGoogle(
            VendorGoogleLoginRequest request);


    // =====================================================
    // GET VENDOR PROFILE
    // =====================================================

    VendorProfileResponse getVendorProfile(
            String vendorId);
    
    
 // =====================================================
 // FORGOT PASSWORD
 // =====================================================

    VendorPasswordResetResponse forgotPassword(String email);

    VendorPasswordResetResponse resetPassword(
            VendorResetPasswordRequest request);
 

}
