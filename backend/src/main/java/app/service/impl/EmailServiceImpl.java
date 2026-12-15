package app.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import app.service.EmailService;

@Service
public class EmailServiceImpl implements EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public void sendOtp(String email, String otp) {
        sendOtpEmail(email, otp);
    }

    // Send OTP for vendor email verification
    @Override
    public void sendOtpEmail(String toEmail, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("CitySpace - Email Verification OTP");

        message.setText(
            "Dear Vendor,\n\n" +
            "Thank you for registering with CitySpace.\n\n" +
            "Your email verification OTP is: " + otp + "\n\n" +
            "This OTP is valid for 5 minutes.\n" +
            "Please do not share this OTP with anyone.\n\n" +
            "Regards,\n" +
            "CitySpace Team"
        );

        mailSender.send(message);
    }

    // Send password reset email
    @Override
    public void sendPasswordResetEmail(String toEmail, String otp) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("CitySpace - Password Reset OTP");

        message.setText(
            "Dear Vendor,\n\n" +
            "We received a request to reset your CitySpace account password.\n\n" +
            "Your 6-digit password reset OTP is: " + otp + "\n\n" +
            "This OTP is valid for 15 minutes.\n" +
            "Please enter this OTP in the application along with your new password to complete the reset.\n" +
            "Please do not share this OTP with anyone.\n\n" +
            "If you did not request a password reset, please ignore this email.\n\n" +
            "Regards,\n" +
            "CitySpace Team"
        );

        mailSender.send(message);
    }
}