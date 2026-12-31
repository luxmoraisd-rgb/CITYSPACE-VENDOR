package app.service;

import app.enums.VerificationType;

public interface EmailService {

    void sendOtp(String email, String otp);

    void sendOtp(String email, String otp, String username);

    void sendOtpEmail(String toEmail, String otp);

    void sendOtpEmail(
            String toEmail,
            String otp,
            VerificationType verificationType);

    void sendOtpEmail(
            String toEmail,
            String otp,
            String username,
            VerificationType verificationType);

    void sendPasswordResetEmail(String toEmail, String resetOtp);

    void sendPasswordResetEmail(
            String toEmail,
            String resetOtp,
            String username);
}
