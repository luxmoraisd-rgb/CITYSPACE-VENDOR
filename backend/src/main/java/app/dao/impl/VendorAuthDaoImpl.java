package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import app.dao.VendorAuthDao;
import app.entity.VendorAuth;
import app.mapper.VendorAuthRowMapper;

@Repository
public class VendorAuthDaoImpl implements VendorAuthDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private VendorAuthRowMapper vendorAuthRowMapper;


    // =====================================================
    // INSERT QUERY
    // =====================================================

    @Value("${vendor.auth.insert}")
    private String insertVendorQuery;


    // =====================================================
    // SELECT QUERIES
    // =====================================================

    @Value("${vendor.auth.find.by.email}")
    private String findByEmailQuery;

    @Value("${vendor.auth.find.by.username}")
    private String findByUsernameQuery;

    @Value("${vendor.auth.find.by.vendorId}")
    private String findByVendorIdQuery;
    
    @Value("${vendor.auth.find.by.googleId}")
    private String findByGoogleIdQuery;



    // =====================================================
    // EXISTS QUERIES
    // =====================================================

    @Value("${vendor.auth.exists.email}")
    private String existsByEmailQuery;

    @Value("${vendor.auth.exists.username}")
    private String existsByUsernameQuery;

    @Value("${vendor.auth.exists.mobileNumber}")
    private String existsByMobileNumberQuery;

    @Value("${vendor.auth.exists.vendorId}")
    private String existsByVendorIdQuery;


    // =====================================================
    // UPDATE QUERIES
    // =====================================================

    @Value("${vendor.auth.update.vendorId}")
    private String updateVendorIdQuery;

    @Value("${vendor.auth.update.password}")
    private String updatePasswordQuery;

    @Value("${vendor.auth.update.accountStatus}")
    private String updateAccountStatusQuery;

    @Value("${vendor.auth.update.emailVerification}")
    private String updateEmailVerificationQuery;
    
    @Value("${vendor.auth.update.lastLogin}")
    private String updateLastLoginQuery;

    @Value("${vendor.auth.update.failedLoginAttempts}")
    private String updateFailedLoginAttemptsQuery;

    @Value("${vendor.auth.update.accountLock}")
    private String updateAccountLockQuery;
    
   

    // =====================================================
    // SAVE VENDOR
    // =====================================================

    @Override
    public Long saveVendor(VendorAuth vendorAuth) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        String temporaryVendorId =
                "T" + UUID.randomUUID().toString().replace("-", "");

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    insertVendorQuery,
                    Statement.RETURN_GENERATED_KEYS
            );

            ps.setString(1, temporaryVendorId);
            ps.setString(2, vendorAuth.getUsername());
            ps.setString(3, vendorAuth.getEmail());
            ps.setString(4, vendorAuth.getCountryCode());
            ps.setString(5, vendorAuth.getMobileNumber());
            ps.setString(6, vendorAuth.getPassword());

            ps.setString(
                    7,
                    vendorAuth.getAuthProvider() != null
                            ? vendorAuth.getAuthProvider().name()
                            : "LOCAL"
            );

            ps.setString(8, vendorAuth.getGoogleId());

            ps.setString(
                    9,
                    vendorAuth.getRole() != null
                            ? vendorAuth.getRole().name()
                            : "VENDOR"
            );

            ps.setString(
                    10,
                    vendorAuth.getAccountStatus() != null
                            ? vendorAuth.getAccountStatus().name()
                            : "PENDING_VERIFICATION"
            );

            ps.setBoolean(11, vendorAuth.isEmailVerified());
            ps.setBoolean(12, vendorAuth.isMobileVerified());

            ps.setInt(
                    13,
                    vendorAuth.getFailedLoginAttempts() != null
                            ? vendorAuth.getFailedLoginAttempts()
                            : 0
            );

            ps.setTimestamp(
                    14,
                    vendorAuth.getAccountLockedUntil() != null
                            ? Timestamp.valueOf(vendorAuth.getAccountLockedUntil())
                            : null
            );

            ps.setTimestamp(
                    15,
                    vendorAuth.getLastLogin() != null
                            ? Timestamp.valueOf(vendorAuth.getLastLogin())
                            : null
            );

            ps.setString(16, vendorAuth.getVendorAddress());

            ps.setString(
                    17,
                    vendorAuth.getVendorIdProofType() != null
                            ? vendorAuth.getVendorIdProofType().name()
                            : null
            );

            ps.setString(18, vendorAuth.getVendorIdProofNumber());
            ps.setString(19, vendorAuth.getVendorIdProofDocument());
            ps.setString(20, vendorAuth.getVendorLocation());
            ps.setBigDecimal(21, vendorAuth.getLatitude());
            ps.setBigDecimal(22, vendorAuth.getLongitude());

            return ps;

        }, keyHolder);

        if (keyHolder.getKey() == null) {
            throw new IllegalStateException(
                    "Unable to generate vendor database ID"
            );
        }

        return keyHolder.getKey().longValue();
    }


    // =====================================================
    // FIND VENDOR BY EMAIL
    // =====================================================

    @Override
    public Optional<VendorAuth> findByEmail(String email) {

        return jdbcTemplate.query(
                findByEmailQuery,
                vendorAuthRowMapper,
                email
        ).stream().findFirst();
    }


    // =====================================================
    // FIND VENDOR BY USERNAME
    // =====================================================

    @Override
    public Optional<VendorAuth> findByUsername(String username) {

        return jdbcTemplate.query(
                findByUsernameQuery,
                vendorAuthRowMapper,
                username
        ).stream().findFirst();
    }


    // =====================================================
    // FIND VENDOR BY VENDOR ID
    // =====================================================

    @Override
    public Optional<VendorAuth> findByVendorId(String vendorId) {

        return jdbcTemplate.query(
                findByVendorIdQuery,
                vendorAuthRowMapper,
                vendorId
        ).stream().findFirst();
    }


    // =====================================================
    // CHECK EMAIL EXISTS
    // =====================================================

    @Override
    public boolean existsByEmail(String email) {

        Integer count = jdbcTemplate.queryForObject(
                existsByEmailQuery,
                Integer.class,
                email
        );

        return count != null && count > 0;
    }


    // =====================================================
    // CHECK USERNAME EXISTS
    // =====================================================

    @Override
    public boolean existsByUsername(String username) {

        Integer count = jdbcTemplate.queryForObject(
                existsByUsernameQuery,
                Integer.class,
                username
        );

        return count != null && count > 0;
    }

    @Override
    public boolean existsByMobileNumber(String mobileNumber) {

        Integer count = jdbcTemplate.queryForObject(
                existsByMobileNumberQuery,
                Integer.class,
                mobileNumber
        );

        return count != null && count > 0;
    }


    // =====================================================
    // CHECK VENDOR ID EXISTS
    // =====================================================

    @Override
    public boolean existsByVendorId(String vendorId) {

        Integer count = jdbcTemplate.queryForObject(
                existsByVendorIdQuery,
                Integer.class,
                vendorId
        );

        return count != null && count > 0;
    }


    // =====================================================
    // UPDATE VENDOR ID
    // =====================================================

    @Override
    public int updateVendorId(Long id, String vendorId) {

        return jdbcTemplate.update(
                updateVendorIdQuery,
                vendorId,
                id
        );
    }


    // =====================================================
    // UPDATE PASSWORD
    // =====================================================

    @Override
    public int updatePassword(String vendorId, String password) {

        return jdbcTemplate.update(
                updatePasswordQuery,
                password,
                vendorId
        );
    }


    // =====================================================
    // UPDATE ACCOUNT STATUS
    // =====================================================

    @Override
    public int updateAccountStatus(
            String vendorId,
            String accountStatus
    ) {

        return jdbcTemplate.update(
                updateAccountStatusQuery,
                accountStatus,
                vendorId
        );
    }


    // =====================================================
    // UPDATE EMAIL VERIFICATION
    // =====================================================

    @Override
    public int updateEmailVerification(
            String vendorId,
            boolean emailVerified
    ) {

        String accountStatus = emailVerified
                ? "ACTIVE"
                : "PENDING_VERIFICATION";

        return jdbcTemplate.update(
                updateEmailVerificationQuery,
                emailVerified,
                accountStatus,
                vendorId
        );
    }
    
 // =====================================================
 // UPDATE LAST LOGIN
 // =====================================================

 @Override
 public int updateLastLogin(String vendorId) {

     return jdbcTemplate.update(
             updateLastLoginQuery,
             vendorId
     );
 }


 // =====================================================
 // UPDATE FAILED LOGIN ATTEMPTS
 // =====================================================

 @Override
 public int updateFailedLoginAttempts(
         String vendorId,
         int attempts
 ) {

     return jdbcTemplate.update(
             updateFailedLoginAttemptsQuery,
             attempts,
             vendorId
     );
 }


 // =====================================================
 // UPDATE ACCOUNT LOCK
 // =====================================================

 @Override
 public int updateAccountLock(
         String vendorId,
         LocalDateTime lockedUntil
 ) {

     return jdbcTemplate.update(
             updateAccountLockQuery,
             Timestamp.valueOf(lockedUntil),
             vendorId
     );
 }
 
 @Override
 public Optional<VendorAuth> findByGoogleId(String googleId) {
     try {
         VendorAuth vendor = jdbcTemplate.queryForObject(
                 findByGoogleIdQuery,
                 vendorAuthRowMapper,
                 googleId
         );

         return Optional.ofNullable(vendor);

     } catch (EmptyResultDataAccessException e) {
         return Optional.empty();
     }
 }

}