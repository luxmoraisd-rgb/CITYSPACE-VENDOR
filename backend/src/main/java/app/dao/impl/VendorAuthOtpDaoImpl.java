package app.dao.impl;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.VendorAuthOtpDao;
import app.entity.VendorAuthOtp;
import app.enums.VerificationType;
import app.mapper.VendorAuthOtpRowMapper;

@Repository
public class VendorAuthOtpDaoImpl implements VendorAuthOtpDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private VendorAuthOtpRowMapper vendorAuthOtpRowMapper;


    // ==========================================
    // INSERT QUERY
    // ==========================================

    @Value("${vendor.otp.insert}")
    private String insertOtpQuery;


    // ==========================================
    // SELECT QUERIES
    // ==========================================

    @Value("${vendor.otp.find.by.id}")
    private String findByOtpIdQuery;

    @Value("${vendor.otp.find.by.vendorId}")
    private String findByVendorIdQuery;

    @Value("${vendor.otp.find.latest}")
    private String findLatestOtpQuery;

    @Value("${vendor.otp.find.by.destination}")
    private String findByDestinationQuery;

    @Value("${vendor.otp.find.by.verificationId}")
    private String findByVerificationIdSql;

    @Value("${vendor.otp.find.latest.by.verificationId}")
    private String findLatestByVerificationIdSql;

    @Value("${vendor.otp.find.by.verificationId.and.type}")
    private String findByVerificationIdAndTypeSql;


    // ==========================================
    // UPDATE QUERIES
    // ==========================================

    @Value("${vendor.otp.update.attempts}")
    private String incrementAttemptsQuery;

    @Value("${vendor.otp.update.consumed}")
    private String markOtpConsumedQuery;

    @Value("${vendor.otp.update.expiry}")
    private String updateExpiryQuery;

    @Value("${vendor.otp.update.lastSentAt}")
    private String updateLastSentAtQuery;

    @Value("${vendor.otp.update.resend}")
    private String resendOtpQuery;


    // ==========================================
    // DELETE QUERIES
    // ==========================================

    @Value("${vendor.otp.delete.by.id}")
    private String deleteByOtpIdQuery;

    @Value("${vendor.otp.delete.by.vendorId}")
    private String deleteByVendorIdQuery;

    @Value("${vendor.otp.delete.by.verificationId}")
    private String deleteByVerificationIdQuery;


    // ==========================================
    // SAVE OTP
    // ==========================================

    @Override
    public int saveOtp(VendorAuthOtp otp) {

        return jdbcTemplate.update(
                insertOtpQuery,
                otp.getVerificationId(),
                otp.getVendorAuth().getVendorId(),
                otp.getOtpHash(),
                otp.getVerificationType().name(),
                otp.getDestination(),
                Timestamp.valueOf(otp.getExpiresAt()),
                otp.getAttempts(),
                otp.getMaxAttempts(),
                otp.getIsConsumed()
        );
    }


    // ==========================================
    // FIND OTP BY ID
    // ==========================================

    @Override
    public Optional<VendorAuthOtp> findByOtpId(Long otpId) {

        return jdbcTemplate.query(
                findByOtpIdQuery,
                vendorAuthOtpRowMapper,
                otpId
        ).stream().findFirst();
    }


    // ==========================================
    // FIND OTP BY VENDOR ID
    // ==========================================

    @Override
    public List<VendorAuthOtp> findByVendorId(String vendorId) {

        return jdbcTemplate.query(
                findByVendorIdQuery,
                vendorAuthOtpRowMapper,
                vendorId
        );
    }


    // ==========================================
    // FIND LATEST OTP
    // ==========================================

    @Override
    public Optional<VendorAuthOtp> findLatestOtp(
            String vendorId,
            VerificationType verificationType) {

        return jdbcTemplate.query(
                findLatestOtpQuery,
                vendorAuthOtpRowMapper,
                vendorId,
                verificationType.name()
        ).stream().findFirst();
    }


    // ==========================================
    // FIND OTP BY DESTINATION
    // ==========================================

    @Override
    public List<VendorAuthOtp> findByDestination(
            String destination,
            VerificationType verificationType) {

        return jdbcTemplate.query(
                findByDestinationQuery,
                vendorAuthOtpRowMapper,
                destination,
                verificationType.name()
        );
    }


    // ==========================================
    // FIND OTP BY VERIFICATION ID
    // ==========================================

    @Override
    public Optional<VendorAuthOtp> findByVerificationId(
            String verificationId) {

        return jdbcTemplate.query(
                findByVerificationIdSql,
                vendorAuthOtpRowMapper,
                verificationId
        ).stream().findFirst();
    }


    // ==========================================
    // FIND LATEST OTP BY VERIFICATION ID
    // ==========================================

    @Override
    public Optional<VendorAuthOtp> findLatestByVerificationId(
            String verificationId) {

        return jdbcTemplate.query(
                findLatestByVerificationIdSql,
                vendorAuthOtpRowMapper,
                verificationId
        ).stream().findFirst();
    }


    // ==========================================
    // FIND OTP BY VERIFICATION ID AND TYPE
    // ==========================================

    @Override
    public Optional<VendorAuthOtp> findByVerificationIdAndType(
            String verificationId,
            VerificationType verificationType) {

        return jdbcTemplate.query(
                findByVerificationIdAndTypeSql,
                vendorAuthOtpRowMapper,
                verificationId,
                verificationType.name()
        ).stream().findFirst();
    }


    // ==========================================
    // INCREMENT OTP ATTEMPTS
    // ==========================================

    @Override
    public int incrementAttempts(Long otpId) {

        return jdbcTemplate.update(
                incrementAttemptsQuery,
                otpId
        );
    }


    // ==========================================
    // MARK OTP AS CONSUMED
    // ==========================================

    @Override
    public int markOtpAsConsumed(Long otpId) {

        return jdbcTemplate.update(
                markOtpConsumedQuery,
                otpId
        );
    }


    // ==========================================
    // UPDATE OTP EXPIRY
    // ==========================================

    @Override
    public int updateExpiry(
            Long otpId,
            LocalDateTime expiresAt) {

        return jdbcTemplate.update(
                updateExpiryQuery,
                Timestamp.valueOf(expiresAt),
                otpId
        );
    }


    // ==========================================
    // UPDATE LAST SENT TIME
    // ==========================================

    @Override
    public int updateLastSentAt(
            Long otpId,
            LocalDateTime lastSentAt) {

        return jdbcTemplate.update(
                updateLastSentAtQuery,
                Timestamp.valueOf(lastSentAt),
                otpId
        );
    }


    // ==========================================
    // RESEND OTP
    // UPDATE EXISTING OTP RECORD
    // ==========================================

    @Override
    public int resendOtp(
            String verificationId,
            String otpHash,
            LocalDateTime expiresAt,
            Integer maxAttempts) {

        return jdbcTemplate.update(
                resendOtpQuery,
                otpHash,
                Timestamp.valueOf(expiresAt),
                maxAttempts,
                verificationId
        );
    }


    // ==========================================
    // DELETE OTP BY ID
    // ==========================================

    @Override
    public int deleteByOtpId(Long otpId) {

        return jdbcTemplate.update(
                deleteByOtpIdQuery,
                otpId
        );
    }


    // ==========================================
    // DELETE OTP BY VENDOR ID
    // ==========================================

    @Override
    public int deleteByVendorId(String vendorId) {

        return jdbcTemplate.update(
                deleteByVendorIdQuery,
                vendorId
        );
    }


    // ==========================================
    // DELETE OTP BY VERIFICATION ID
    // ==========================================

    @Override
    public int deleteByVerificationId(String verificationId) {

        return jdbcTemplate.update(
                deleteByVerificationIdQuery,
                verificationId
        );
    }

}