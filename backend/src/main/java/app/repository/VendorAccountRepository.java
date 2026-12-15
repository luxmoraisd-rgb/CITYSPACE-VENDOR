package app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import app.entity.VendorAccount;

public interface VendorAccountRepository extends JpaRepository<VendorAccount, String> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByUsernameIgnoreCase(String username);

    Optional<VendorAccount> findByEmailIgnoreCase(String email);
}
