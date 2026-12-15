
package app.repository;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class EmailOtpRepository {

    private final JdbcTemplate jdbcTemplate;

    @Value("${otp.save}")
    private String saveOtpSql;

    @Value("${otp.getByEmail}")
    private String getOtpSql;

    @Value("${otp.incrementAttempts}")
    private String incrementAttemptsSql;

    @Value("${otp.markVerified}")
    private String markVerifiedSql;

    @Value("${otp.getVerified}")
    private String getVerifiedSql;

    @Value("${otp.markConsumed}")
    private String markConsumedSql;

    public EmailOtpRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // SAVE OTP
    public int saveOtp(
            String email,
            String firstName,
            String lastName,
            String otpHash) {

        return jdbcTemplate.update(
                saveOtpSql,
                email,
                firstName,
                lastName,
                otpHash
        );
    }

    // GET OTP DETAILS
    public Map<String, Object> getOtp(String email) {

        List<Map<String, Object>> results =
                jdbcTemplate.queryForList(getOtpSql, email);

        return results.isEmpty() ? null : results.get(0);
    }

    // INCREMENT INVALID OTP ATTEMPTS
    public int incrementAttempts(String email) {

        return jdbcTemplate.update(
                incrementAttemptsSql,
                email
        );
    }

    // MARK EMAIL AS VERIFIED
    public int markVerified(String email) {
        return jdbcTemplate.update(markVerifiedSql, email);
    }

    // GET VERIFIED EMAIL DETAILS
    public Map<String, Object> getVerified(String email) {

        List<Map<String, Object>> results =
                jdbcTemplate.queryForList(
                        getVerifiedSql,
                        email
                );

        return results.isEmpty() ? null : results.get(0);
    }

    // MARK OTP AS CONSUMED
    public int markConsumed(String email) {

        return jdbcTemplate.update(
                markConsumedSql,
                email
        );
    }
}

