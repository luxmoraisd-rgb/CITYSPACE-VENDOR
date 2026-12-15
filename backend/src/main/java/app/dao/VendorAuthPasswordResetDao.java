package app.dao;

import java.util.List;
import java.util.Optional;

import app.entity.VendorAuthPasswordReset;

public interface VendorAuthPasswordResetDao {

    // ==========================================
    // INSERT PASSWORD RESET TOKEN
    // ==========================================

    int savePasswordResetToken(VendorAuthPasswordReset reset);


    // ==========================================
    // FIND PASSWORD RESET TOKEN
    // ==========================================

    Optional<VendorAuthPasswordReset> findByResetId(Long resetId);

    List<VendorAuthPasswordReset> findByVendorId(String vendorId);

    Optional<VendorAuthPasswordReset> findByTokenHash(String tokenHash);

    Optional<VendorAuthPasswordReset> findValidToken(String tokenHash);

    Optional<VendorAuthPasswordReset> findLatestToken(String vendorId);


    // ==========================================
    // UPDATE PASSWORD RESET TOKEN
    // ==========================================

    int markAsUsed(Long resetId);

    int markAsUsedByTokenHash(String tokenHash);

    int invalidateAllByVendorId(String vendorId);


    // ==========================================
    // DELETE PASSWORD RESET TOKEN
    // ==========================================

    int deleteByResetId(Long resetId);

    int deleteExpiredTokens();

}