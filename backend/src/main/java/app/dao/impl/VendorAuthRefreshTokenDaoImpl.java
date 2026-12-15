package app.dao.impl;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.VendorAuthRefreshTokenDao;
import app.entity.VendorAuthRefreshToken;
import app.mapper.VendorAuthRefreshTokenRowMapper;

@Repository
public class VendorAuthRefreshTokenDaoImpl implements VendorAuthRefreshTokenDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private VendorAuthRefreshTokenRowMapper refreshTokenRowMapper;


    // ==========================================
    // INSERT QUERY
    // ==========================================

    @Value("${vendor.refreshToken.insert}")
    private String insertRefreshTokenQuery;


    // ==========================================
    // SELECT QUERIES
    // ==========================================

    @Value("${vendor.refreshToken.find.by.id}")
    private String findByTokenIdQuery;

    @Value("${vendor.refreshToken.find.by.vendorId}")
    private String findByVendorIdQuery;

    @Value("${vendor.refreshToken.find.by.hash}")
    private String findByTokenHashQuery;

    @Value("${vendor.refreshToken.find.valid}")
    private String findValidTokenQuery;

    @Value("${vendor.refreshToken.find.active.by.vendorId}")
    private String findActiveTokensQuery;


    // ==========================================
    // UPDATE QUERIES
    // ==========================================

    @Value("${vendor.refreshToken.update.revoke}")
    private String revokeByTokenIdQuery;

    @Value("${vendor.refreshToken.update.revoke.by.hash}")
    private String revokeByTokenHashQuery;

    @Value("${vendor.refreshToken.update.revoke.all}")
    private String revokeAllByVendorIdQuery;


    // ==========================================
    // DELETE QUERIES
    // ==========================================

    @Value("${vendor.refreshToken.delete.by.id}")
    private String deleteByTokenIdQuery;

    @Value("${vendor.refreshToken.delete.expired}")
    private String deleteExpiredTokensQuery;


    // ==========================================
    // SAVE REFRESH TOKEN
    // ==========================================

    @Override
    public int saveRefreshToken(VendorAuthRefreshToken refreshToken) {

        return jdbcTemplate.update(
                insertRefreshTokenQuery,
                refreshToken.getVendorAuth().getVendorId(),
                refreshToken.getTokenHash(),
                Timestamp.valueOf(refreshToken.getExpiresAt()),
                refreshToken.getIsRevoked(),
                refreshToken.getRevokedAt() != null
                        ? Timestamp.valueOf(refreshToken.getRevokedAt())
                        : null,
                refreshToken.getDeviceInfo(),
                refreshToken.getIpAddress()
        );
    }


    // ==========================================
    // FIND REFRESH TOKEN BY ID
    // ==========================================

    @Override
    public Optional<VendorAuthRefreshToken> findByTokenId(Long tokenId) {

        return jdbcTemplate.query(
                findByTokenIdQuery,
                refreshTokenRowMapper,
                tokenId
        ).stream().findFirst();
    }


    // ==========================================
    // FIND REFRESH TOKENS BY VENDOR ID
    // ==========================================

    @Override
    public List<VendorAuthRefreshToken> findByVendorId(String vendorId) {

        return jdbcTemplate.query(
                findByVendorIdQuery,
                refreshTokenRowMapper,
                vendorId
        );
    }


    // ==========================================
    // FIND BY TOKEN HASH
    // ==========================================

    @Override
    public Optional<VendorAuthRefreshToken> findByTokenHash(String tokenHash) {

        return jdbcTemplate.query(
                findByTokenHashQuery,
                refreshTokenRowMapper,
                tokenHash
        ).stream().findFirst();
    }


    // ==========================================
    // FIND VALID REFRESH TOKEN
    // ==========================================

    @Override
    public Optional<VendorAuthRefreshToken> findValidToken(String tokenHash) {

        return jdbcTemplate.query(
                findValidTokenQuery,
                refreshTokenRowMapper,
                tokenHash
        ).stream().findFirst();
    }


    // ==========================================
    // FIND ACTIVE TOKENS BY VENDOR ID
    // ==========================================

    @Override
    public List<VendorAuthRefreshToken> findActiveTokensByVendorId(String vendorId) {

        return jdbcTemplate.query(
                findActiveTokensQuery,
                refreshTokenRowMapper,
                vendorId
        );
    }


    // ==========================================
    // REVOKE TOKEN BY ID
    // ==========================================

    @Override
    public int revokeByTokenId(Long tokenId) {

        return jdbcTemplate.update(
                revokeByTokenIdQuery,
                tokenId
        );
    }


    // ==========================================
    // REVOKE TOKEN BY HASH
    // ==========================================

    @Override
    public int revokeByTokenHash(String tokenHash) {

        return jdbcTemplate.update(
                revokeByTokenHashQuery,
                tokenHash
        );
    }


    // ==========================================
    // REVOKE ALL TOKENS BY VENDOR ID
    // ==========================================

    @Override
    public int revokeAllByVendorId(String vendorId) {

        return jdbcTemplate.update(
                revokeAllByVendorIdQuery,
                vendorId
        );
    }


    // ==========================================
    // DELETE TOKEN BY ID
    // ==========================================

    @Override
    public int deleteByTokenId(Long tokenId) {

        return jdbcTemplate.update(
                deleteByTokenIdQuery,
                tokenId
        );
    }


    // ==========================================
    // DELETE EXPIRED TOKENS
    // ==========================================

    @Override
    public int deleteExpiredTokens() {

        return jdbcTemplate.update(deleteExpiredTokensQuery);
    }

}