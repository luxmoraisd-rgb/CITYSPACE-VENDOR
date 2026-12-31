
package app.service.impl;

import java.security.SecureRandom;
import java.util.Locale;
import java.util.Map;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.EmailOtpDao;
import app.dao.VendorProfileDao;
import app.dto.EmailOtpRequest;
import app.dto.VendorProfileRequest;
import app.service.EmailService;
import app.service.VendorProfileService;

@Service
public class VendorProfileServiceImpl implements VendorProfileService {

    private final VendorProfileDao vendorProfileDao;
    private final EmailOtpDao emailOtpDao;
    private final EmailService emailService;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    private final SecureRandom secureRandom = new SecureRandom();

    public VendorProfileServiceImpl(
            VendorProfileDao vendorProfileDao,
            EmailOtpDao emailOtpDao,
            EmailService emailService) {

        this.vendorProfileDao = vendorProfileDao;
        this.emailOtpDao = emailOtpDao;
        this.emailService = emailService;
    }

    // STEP 1: SEND OTP
    @Override
    public void sendOtp(VendorProfileRequest request) {

        String vendorId = request.vendorId().trim();
        String email = normalizeEmail(request.email());

        String firstName = request.firstName().trim();
        String lastName = request.lastName().trim();

        // Check vendor ID and email belong together
        if (!vendorProfileDao.existsByVendorIdAndEmail(vendorId, email)) {
            throw new IllegalArgumentException(
                    "Vendor ID and email do not match."
            );
        }

        // Generate six-digit OTP
        String otp = String.format(
                "%06d",
                secureRandom.nextInt(1_000_000)
        );

        String otpHash = passwordEncoder.encode(otp);

        int result = emailOtpDao.saveOtp(
                email,
                firstName,
                lastName,
                otpHash
        );

        if (result != 1) {
            throw new RuntimeException("Unable to generate OTP.");
        }

        emailService.sendOtp(email, otp, firstName);
    }

    // STEP 2: VERIFY OTP
    @Override
    public void verifyOtp(EmailOtpRequest request) {

        String email = normalizeEmail(request.email());

        Map<String, Object> otpDetails = emailOtpDao.getOtp(email);

        if (otpDetails == null) {
            throw new IllegalArgumentException(
                    "Please request an OTP first."
            );
        }

        if (otpDetails.get("consumed_at") != null) {
            throw new IllegalArgumentException(
                    "This OTP has already been used."
            );
        }

        if (otpDetails.get("verified_at") != null) {
            throw new IllegalArgumentException(
                    "Email is already verified."
            );
        }

        Number attempts = (Number) otpDetails.get("attempts");

        if (attempts != null && attempts.intValue() >= 5) {
            throw new IllegalArgumentException(
                    "Maximum OTP attempts exceeded. Request a new OTP."
            );
        }

        String otpHash = (String) otpDetails.get("otp_hash");

        boolean validOtp = passwordEncoder.matches(
                request.otp(),
                otpHash
        );

        if (!validOtp) {
            emailOtpDao.incrementAttempts(email);

            throw new IllegalArgumentException(
                    "Invalid OTP. Please try again."
            );
        }

        int updated = emailOtpDao.markVerified(email);

        if (updated != 1) {
            throw new IllegalArgumentException(
                    "OTP expired or verification failed. Request a new OTP."
            );
        }
    }

    // STEP 3: SAVE VENDOR PROFILE
    @Override
    @Transactional
    public void saveProfile(String vendorId, String requestedEmail) {

        if (vendorId == null || vendorId.isBlank()) {
            throw new IllegalArgumentException("Vendor ID is required.");
        }

        vendorId = vendorId.trim();

        String email = normalizeEmail(requestedEmail);

        // Verify vendor ID and email
        if (!vendorProfileDao.existsByVendorIdAndEmail(vendorId, email)) {
            throw new IllegalArgumentException(
                    "Vendor ID and email do not match."
            );
        }

        // Check OTP verification
        Map<String, Object> verifiedDetails =
                emailOtpDao.getVerified(email);

        if (verifiedDetails == null) {
            throw new IllegalArgumentException(
                    "Please verify your email before saving the profile."
            );
        }

        String firstName = (String) verifiedDetails.get("first_name");
        String lastName = (String) verifiedDetails.get("last_name");

        String vendorName = firstName + " " + lastName;

        // Update existing vendor record
        int result = vendorProfileDao.updateVendorProfile(
                vendorId,
                vendorName
        );

        if (result != 1) {
            throw new RuntimeException(
                    "Unable to update vendor profile."
            );
        }

        // Consume OTP after successful update
        int consumed = emailOtpDao.markConsumed(email);

        if (consumed != 1) {
            throw new RuntimeException(
                    "Unable to complete email verification."
            );
        }
    }

    // NORMALIZE EMAIL
    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required.");
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }
}
