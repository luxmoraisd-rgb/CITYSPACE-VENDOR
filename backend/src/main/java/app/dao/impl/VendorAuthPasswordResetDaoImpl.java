package app.dao.impl;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.VendorAuthPasswordResetDao;
import app.entity.VendorAuthPasswordReset;
import app.mapper.VendorAuthPasswordResetRowMapper;

@Repository
public class VendorAuthPasswordResetDaoImpl implements VendorAuthPasswordResetDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private VendorAuthPasswordResetRowMapper passwordResetRowMapper;


    // ==========================================
    // INSERT QUERY
    // ==========================================

    @Value("${vendor.passwordReset.insert}")
    private String insertPasswordResetQuery;


    // ==========================================
    // SELECT QUERIES
    // ==========================================

    @Value("${vendor.passwordReset.find.by.id}")
    private String findByResetIdQuery;

    @Value("${vendor.passwordReset.find.by.vendorId}")
    private String findByVendorIdQuery;

    @Value("${vendor.passwordReset.find.by.hash}")
    private String findByTokenHashQuery;

    @Value("${vendor.passwordReset.find.valid}")
    private String findValidTokenQuery;

    @Value("${vendor.passwordReset.find.latest}")
    private String findLatestTokenQuery;


    // ==========================================
    // UPDATE QUERIES
    // ==========================================

    @Value("${vendor.passwordReset.update.used}")
    private String markAsUsedQuery;

    @Value("${vendor.passwordReset.update.used.by.hash}")
    private String markAsUsedByTokenHashQuery;

    @Value("${vendor.passwordReset.update.invalidate.all}")
    private String invalidateAllByVendorIdQuery;


    // ==========================================
    // DELETE QUERIES
    // ==========================================

    @Value("${vendor.passwordReset.delete.by.id}")
    private String deleteByResetIdQuery;

    @Value("${vendor.passwordReset.delete.expired}")
    private String deleteExpiredTokensQuery;


    // ==========================================
    // SAVE PASSWORD RESET TOKEN
    // ==========================================

    @Override
    public int savePasswordResetToken(VendorAuthPasswordReset reset) {

        return jdbcTemplate.update(
                insertPasswordResetQuery,
                reset.getVendorAuth().getVendorId(),
                reset.getTokenHash(),
                Timestamp.valueOf(reset.getExpiresAt()),
                reset.getIsUsed(),
                reset.getUsedAt() != null
                        ? Timestamp.valueOf(reset.getUsedAt())
                        : null
        );
    }


    // ==========================================
    // FIND PASSWORD RESET BY ID
    // ==========================================

    @Override
    public Optional<VendorAuthPasswordReset> findByResetId(Long resetId) {

        return jdbcTemplate.query(
                findByResetIdQuery,
                passwordResetRowMapper,
                resetId
        ).stream().findFirst();
    }


    // ==========================================
    // FIND PASSWORD RESET BY VENDOR ID
    // ==========================================

    @Override
    public List<VendorAuthPasswordReset> findByVendorId(String vendorId) {

        return jdbcTemplate.query(
                findByVendorIdQuery,
                passwordResetRowMapper,
                vendorId
        );
    }


    // ==========================================
    // FIND PASSWORD RESET BY TOKEN HASH
    // ==========================================

    @Override
    public Optional<VendorAuthPasswordReset> findByTokenHash(String tokenHash) {

        return jdbcTemplate.query(
                findByTokenHashQuery,
                passwordResetRowMapper,
                tokenHash
        ).stream().findFirst();
    }


    // ==========================================
    // FIND VALID PASSWORD RESET TOKEN
    // ==========================================

    @Override
    public Optional<VendorAuthPasswordReset> findValidToken(String tokenHash) {

        return jdbcTemplate.query(
                findValidTokenQuery,
                passwordResetRowMapper,
                tokenHash
        ).stream().findFirst();
    }


    // ==========================================
    // FIND LATEST PASSWORD RESET TOKEN
    // ==========================================

    @Override
    public Optional<VendorAuthPasswordReset> findLatestToken(String vendorId) {

        return jdbcTemplate.query(
                findLatestTokenQuery,
                passwordResetRowMapper,
                vendorId
        ).stream().findFirst();
    }


    // ==========================================
    // MARK PASSWORD RESET TOKEN AS USED
    // ==========================================

    @Override
    public int markAsUsed(Long resetId) {

        return jdbcTemplate.update(
                markAsUsedQuery,
                resetId
        );
    }


    // ==========================================
    // MARK TOKEN AS USED BY HASH
    // ==========================================

    @Override
    public int markAsUsedByTokenHash(String tokenHash) {

        return jdbcTemplate.update(
                markAsUsedByTokenHashQuery,
                tokenHash
        );
    }


    // ==========================================
    // INVALIDATE ALL TOKENS BY VENDOR ID
    // ==========================================

    @Override
    public int invalidateAllByVendorId(String vendorId) {

        return jdbcTemplate.update(
                invalidateAllByVendorIdQuery,
                vendorId
        );
    }


    // ==========================================
    // DELETE PASSWORD RESET BY ID
    // ==========================================

    @Override
    public int deleteByResetId(Long resetId) {

        return jdbcTemplate.update(
                deleteByResetIdQuery,
                resetId
        );
    }


    // ==========================================
    // DELETE EXPIRED PASSWORD RESET TOKENS
    // ==========================================

    @Override
    public int deleteExpiredTokens() {

        return jdbcTemplate.update(deleteExpiredTokensQuery);
    }

}