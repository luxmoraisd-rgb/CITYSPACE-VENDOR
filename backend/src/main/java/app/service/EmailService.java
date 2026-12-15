package app.service;

public interface EmailService {

    void sendOtp(String email, String otp);

    // Send OTP for vendor email verification
    void sendOtpEmail(String toEmail, String otp);

    // Send password reset email
    void sendPasswordResetEmail(String toEmail, String resetLink);
}
