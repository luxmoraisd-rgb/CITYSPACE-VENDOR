
package app.dao.impl;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import app.dao.EmailOtpDao;
import app.repository.EmailOtpRepository;

@Repository
public class EmailOtpDaoImpl implements EmailOtpDao {

    @Autowired
    private EmailOtpRepository emailOtpRepository;

    @Override
    public int saveOtp(
            String email,
            String firstName,
            String lastName,
            String otpHash) {

        return emailOtpRepository.saveOtp(
                email,
                firstName,
                lastName,
                otpHash
        );
    }

    @Override
    public Map<String, Object> getOtp(String email) {

        return emailOtpRepository.getOtp(email);
    }

    @Override
    public int incrementAttempts(String email) {

        return emailOtpRepository.incrementAttempts(email);
    }

    @Override
    public int markVerified(String email) {

        return emailOtpRepository.markVerified(email);
    }

    @Override
    public Map<String, Object> getVerified(String email) {

        return emailOtpRepository.getVerified(email);
    }

    @Override
    public int markConsumed(String email) {

        return emailOtpRepository.markConsumed(email);
    }
}
