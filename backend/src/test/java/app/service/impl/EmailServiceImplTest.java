package app.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import java.util.Properties;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import app.enums.VerificationType;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;

@ExtendWith(MockitoExtension.class)
class EmailServiceImplTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private EmailServiceImpl emailService;

    @BeforeEach
    void setUp() throws Exception {
        ReflectionTestUtils.setField(emailService, "fromEmail", "no-reply@cityspace.example");
        when(mailSender.createMimeMessage())
                .thenReturn(new MimeMessage(Session.getInstance(new Properties())));
        doNothing().when(mailSender).send(any(MimeMessage.class));
    }

    @Test
    void sendsBrandedEmailVerificationOtp() throws Exception {
        MimeMessage message = sendOtp(VerificationType.EMAIL);
        String html = findHtml(message);

        assertEquals("CitySpace - Email Verification Code", message.getSubject());
        assertTrue(html.contains("Email Verification"));
        assertTrue(html.contains("123456"));
        assertTrue(html.contains("Valid for 5 minutes only"));
        assertTrue(html.contains("cid:cityspaceLogo"));
        assertTrue(hasInlineLogo(message));
    }

    @Test
    void sendsLoginVerificationOtpWithLoginCopy() throws Exception {
        MimeMessage message = sendOtp(VerificationType.LOGIN);
        String html = findHtml(message);

        assertEquals("CitySpace - Login Verification Code", message.getSubject());
        assertTrue(html.contains("Login Verification"));
        assertTrue(html.contains("sign in to your CitySpace vendor account"));
        assertTrue(html.contains("Valid for 5 minutes only"));
    }

    @Test
    void includesUsernameInOtpGreeting() throws Exception {
        emailService.sendOtpEmail(
                "vendor@example.com",
                "123456",
                "cityspace_vendor",
                VerificationType.EMAIL);
        String html = findHtml(getLastSentMessage());

        assertTrue(html.contains("Hello, cityspace_vendor,"));
    }

    @Test
    void escapesUsernameInOtpGreeting() throws Exception {
        emailService.sendOtpEmail(
                "vendor@example.com",
                "123456",
                "<vendor>",
                VerificationType.EMAIL);
        String html = findHtml(getLastSentMessage());

        assertTrue(html.contains("Hello, &lt;vendor&gt;,"));
        assertFalse(html.contains("Hello, <vendor>,"));
    }

    @Test
    void sendsPasswordResetOtpWithResetExpiry() throws Exception {
        emailService.sendPasswordResetEmail("vendor@example.com", "654321");
        MimeMessage message = getLastSentMessage();
        String html = findHtml(message);

        assertEquals("CitySpace - Password Reset Code", message.getSubject());
        assertTrue(html.contains("Password Reset Verification"));
        assertTrue(html.contains("654321"));
        assertTrue(html.contains("Valid for 15 minutes only"));
        assertTrue(html.contains("Your password will not be changed"));
    }

    @Test
    void escapesOtpBeforeInsertingItIntoHtml() throws Exception {
        emailService.sendOtpEmail("vendor@example.com", "<123456>");
        String html = findHtml(getLastSentMessage());

        assertTrue(html.contains("&lt;123456&gt;"));
        assertFalse(html.contains("<123456>"));
    }

    private MimeMessage sendOtp(VerificationType type) throws Exception {
        emailService.sendOtpEmail("vendor@example.com", "123456", type);
        return getLastSentMessage();
    }

    private MimeMessage getLastSentMessage() throws Exception {
        ArgumentCaptor<MimeMessage> captor = ArgumentCaptor.forClass(MimeMessage.class);
        Mockito.verify(mailSender).send(captor.capture());
        MimeMessage message = captor.getValue();
        message.saveChanges();
        return message;
    }

    private String findHtml(Part part) throws Exception {
        if (part.isMimeType("text/html")) {
            return (String) part.getContent();
        }
        if (part.isMimeType("multipart/*")) {
            Multipart multipart = (Multipart) part.getContent();
            for (int i = 0; i < multipart.getCount(); i++) {
                String html = findHtml(multipart.getBodyPart(i));
                if (html != null) {
                    return html;
                }
            }
        }
        return null;
    }

    private boolean hasInlineLogo(Part part) throws Exception {
        String[] contentIds = part.getHeader("Content-ID");
        if (contentIds != null && contentIds[0].contains("cityspaceLogo")) {
            return true;
        }
        if (part.isMimeType("multipart/*")) {
            Multipart multipart = (Multipart) part.getContent();
            for (int i = 0; i < multipart.getCount(); i++) {
                if (hasInlineLogo(multipart.getBodyPart(i))) {
                    return true;
                }
            }
        }
        return false;
    }
}