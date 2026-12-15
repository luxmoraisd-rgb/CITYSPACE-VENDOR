package app.dao;

import java.util.List;
import java.util.Optional;

import app.entity.VendorAuthRefreshToken;

public interface VendorAuthRefreshTokenDao {

    // ==========================================
    // INSERT REFRESH TOKEN
    // ==========================================

    int saveRefreshToken(VendorAuthRefreshToken refreshToken);


    // ==========================================
    // FIND REFRESH TOKEN
    // ==========================================

    Optional<VendorAuthRefreshToken> findByTokenId(Long tokenId);

    List<VendorAuthRefreshToken> findByVendorId(String vendorId);

    Optional<VendorAuthRefreshToken> findByTokenHash(String tokenHash);

    Optional<VendorAuthRefreshToken> findValidToken(String tokenHash);

    List<VendorAuthRefreshToken> findActiveTokensByVendorId(String vendorId);


    // ==========================================
    // REVOKE REFRESH TOKEN
    // ==========================================

    int revokeByTokenId(Long tokenId);

    int revokeByTokenHash(String tokenHash);

    int revokeAllByVendorId(String vendorId);


    // ==========================================
    // DELETE REFRESH TOKEN
    // ==========================================

    int deleteByTokenId(Long tokenId);

    int deleteExpiredTokens();

}