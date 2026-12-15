package app.dao;

import java.time.LocalDateTime;
import java.util.Optional;

import app.entity.VendorAuth;

public interface VendorAuthDao {

    // ==========================================
    // INSERT VENDOR
    // ==========================================

    Long saveVendor(VendorAuth vendorAuth);


    // ==========================================
    // FIND VENDOR
    // ==========================================

    Optional<VendorAuth> findByEmail(String email);

    Optional<VendorAuth> findByUsername(String username);

    Optional<VendorAuth> findByVendorId(String vendorId);
    
    Optional<VendorAuth> findByGoogleId(String googleId);


    // ==========================================
    // CHECK EXISTING VENDOR
    // ==========================================

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByMobileNumber(String mobileNumber);

    boolean existsByVendorId(String vendorId);


    // ==========================================
    // UPDATE VENDOR
    // ==========================================

    int updateVendorId(Long id, String vendorId);

    int updatePassword(String vendorId, String password);

    int updateAccountStatus(String vendorId, String accountStatus);
    
 // ==========================================
 // LOGIN SECURITY UPDATES
 // ==========================================

 int updateLastLogin(String vendorId);

 int updateFailedLoginAttempts(String vendorId, int attempts);

 int updateAccountLock(String vendorId, LocalDateTime lockedUntil);

    int updateEmailVerification(String vendorId, boolean emailVerified);

}