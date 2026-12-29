package app.service.impl;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import app.enums.VerificationType;
import app.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailServiceImpl implements EmailService {

    private static final String LOGO_CID = "cityspaceLogo";
    private static final String TEMPLATE_PATH = "email/otp-template.html";

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public void sendOtp(String email, String otp) {
        sendOtpEmail(email, otp);
    }

    @Override
    public void sendOtp(String email, String otp, String username) {
        sendOtpEmail(email, otp, username, VerificationType.EMAIL);
    }

    // Send OTP for vendor email verification
    @Override
    public void sendOtpEmail(String toEmail, String otp) {
        sendOtpEmail(toEmail, otp, VerificationType.EMAIL);
    }

    @Override
    public void sendOtpEmail(
            String toEmail,
            String otp,
            VerificationType verificationType) {

        sendOtpEmail(toEmail, otp, null, verificationType);
    }

    @Override
    public void sendOtpEmail(
            String toEmail,
            String otp,
            String username,
            VerificationType verificationType) {

        OtpEmailContent content = switch (verificationType) {

        case LOGIN -> new OtpEmailContent(
                "CitySpace - Login Verification Code",
                "Secure Login to Your CitySpace Vendor Account",
                "We received a request to sign in to your CitySpace vendor account. "
                        + "To protect your account and business information, "
                        + "please enter the one-time password (OTP) below to verify your identity "
                        + "and securely access your Vendor Dashboard, manage your listings, "
                        + "track bookings, and monitor your business activities.",
                "5 minutes",
                "If you did not try to sign in, please ignore this email. "
                        + "Never share this verification code with anyone, "
                        + "including CitySpace support representatives.");

        case EMAIL, MOBILE -> new OtpEmailContent(
                "CitySpace - Account Verification Code",
                "Verify Your CitySpace Vendor Account",
                "Thank you for choosing CitySpace as your business partner. "
                        + "To complete your account verification and ensure the security "
                        + "of your business information, please enter the one-time password "
                        + "(OTP) provided below. Once verified, you can continue setting up "
                        + "your vendor profile and explore the tools available to manage "
                        + "and grow your business with CitySpace.",
                "5 minutes",
                "If you did not request this verification code, please ignore this email. "
                        + "For your security, do not share this code with anyone.");
        };

        sendOtpHtmlEmail(toEmail, otp, username, content);
    }

    @Override
    public void sendPasswordResetEmail(String toEmail, String otp) {
        sendPasswordResetEmail(toEmail, otp, null);
    }

    @Override
 
        public void sendPasswordResetEmail(
                String toEmail,
                String otp,
                String username) {

        sendOtpHtmlEmail(
                toEmail,
                otp,
                username,
                new OtpEmailContent(
                        "CitySpace - Password Reset Code",
                        "Reset Your CitySpace Vendor Account Password",
                        "We received a request to reset the password for your "
                                + "CitySpace vendor account. Protecting your account, "
                                + "personal information, and business details is important "
                                + "to us. To verify your identity and securely proceed "
                                + "with the password reset process, please enter the "
                                + "one-time password (OTP) provided below. Once your "
                                + "identity has been verified, you can create a new "
                                + "password and regain access to your Vendor Dashboard. "
                                + "Please choose a strong and unique password to help "
                                + "protect your business listings, customer bookings, "
                                + "earnings, and other sensitive account information "
                                + "from unauthorized access.",
                        "15 minutes",
                        "If you did not request a password reset, please ignore "
                                + "this email. Your password will remain unchanged "
                                + "unless the reset process is completed. For your "
                                + "security, never share your OTP, password, or account "
                                + "credentials with anyone, including CitySpace support "
                                + "representatives."));
        }

        private void sendOtpHtmlEmail(
            String toEmail,
            String otp,
            String username,
            OtpEmailContent content) {
                MimeMessage message = mailSender.createMimeMessage();
                try {
                        MimeMessageHelper helper = new MimeMessageHelper(
                                message,
                                true,
                                StandardCharsets.UTF_8.name());
                        helper.setFrom(fromEmail);
                        helper.setTo(toEmail);
                        helper.setSubject(content.subject());
                        String html = renderTemplate(content, otp, username);
                        helper.setText(plainTextFrom(html), html);
                        helper.addInline(
                                LOGO_CID,
                                new ClassPathResource("email/cityspace-logo.png"),
                                "image/png");
                        mailSender.send(message);
                        } catch (MessagingException | IOException e) {
                        throw new IllegalStateException("Unable to create verification email", e);
                        }
    }

    private String renderTemplate(
            OtpEmailContent content,
            String otp,
            String username) throws IOException {
        String html;
        try (var input = new ClassPathResource(TEMPLATE_PATH).getInputStream()) {
            html = new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }

        return html
                .replace("{{title}}", escapeHtml(content.title()))
                .replace("{{logo_cid}}", LOGO_CID)
                .replace("{{username}}", escapeHtml(
                        username == null || username.isBlank() ? "there" : username.trim()))
                .replace("{{description}}", escapeHtml(content.description()))
                .replace("{{otp_code}}", escapeHtml(otp))
                .replace("{{validity}}", escapeHtml(content.validity()))
                .replace("{{security_note}}", escapeHtml(content.securityNote()));
    }

    private String plainTextFrom(String html) {
        return html.replaceAll("<[^>]*>", " ")
                .replace("&copy;", "(c)")
                .replaceAll("\\s+", " ")
                .trim();
    }

    private String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    private record OtpEmailContent(
            String subject,
            String title,
            String description,
            String validity,
            String securityNote) {
    }
}