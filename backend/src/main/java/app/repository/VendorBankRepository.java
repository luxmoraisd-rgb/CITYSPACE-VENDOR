package app.repository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class VendorBankRepository {

    private final JdbcTemplate jdbcTemplate;
    private final String saveBankSql;

    public VendorBankRepository(
            JdbcTemplate jdbcTemplate,
            @Value("${vendorBank.save}") String saveBankSql) {

        this.jdbcTemplate = jdbcTemplate;
        this.saveBankSql = saveBankSql;
    }

    public int saveBankDetails(
            String vendorId,
            String accountNumber,
            String accountHolderName,
            String bankName,
            String ifscCode,
            String branchAddress,
            String bankDocumentPath) {

        return jdbcTemplate.update(
            saveBankSql,
            vendorId,
            accountNumber,
            accountHolderName,
            bankName,
            ifscCode,
            branchAddress,
            bankDocumentPath
        );
    }
}