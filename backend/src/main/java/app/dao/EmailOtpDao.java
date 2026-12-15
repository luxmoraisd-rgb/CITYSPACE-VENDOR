
package app.dao;

import java.util.Map;

public interface EmailOtpDao {

    int saveOtp(
            String email,
            String firstName,
            String lastName,
            String otpHash
    );

    Map<String, Object> getOtp(String email);

    int incrementAttempts(String email);

    int markVerified(String email);

    Map<String, Object> getVerified(String email);

    int markConsumed(String email);
}
