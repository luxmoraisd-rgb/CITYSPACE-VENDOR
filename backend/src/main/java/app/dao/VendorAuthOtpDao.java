package app.dao;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import app.entity.VendorAuthOtp;
import app.enums.VerificationType;

public interface VendorAuthOtpDao {

    // ==========================================
    // INSERT OTP
    // ==========================================

    int saveOtp(VendorAuthOtp otp);


    // ==========================================
    // FIND OTP
    // ==========================================

    Optional<VendorAuthOtp> findByOtpId(Long otpId);

    List<VendorAuthOtp> findByVendorId(String vendorId);

    Optional<VendorAuthOtp> findLatestOtp(
            String vendorId,
            VerificationType verificationType
    );

    List<VendorAuthOtp> findByDestination(
            String destination,
            VerificationType verificationType
    );


    // ==========================================
    // FIND OTP BY VERIFICATION ID
    // ==========================================

    Optional<VendorAuthOtp> findByVerificationId(String verificationId);

    Optional<VendorAuthOtp> findLatestByVerificationId(String verificationId);

    Optional<VendorAuthOtp> findByVerificationIdAndType(
            String verificationId,
            VerificationType verificationType
    );


    // ==========================================
    // UPDATE OTP
    // ==========================================

    int incrementAttempts(Long otpId);

    int markOtpAsConsumed(Long otpId);

    int updateExpiry(
            Long otpId,
            LocalDateTime expiresAt
    );

    int updateLastSentAt(
            Long otpId,
            LocalDateTime lastSentAt
    );


    // ==========================================
    // RESEND OTP
    // ==========================================

    int resendOtp(
            String verificationId,
            String otpHash,
            LocalDateTime expiresAt,
            Integer maxAttempts
    );


    // ==========================================
    // DELETE OTP
    // ==========================================

    int deleteByOtpId(Long otpId);

    int deleteByVendorId(String vendorId);

    int deleteByVerificationId(String verificationId);

}