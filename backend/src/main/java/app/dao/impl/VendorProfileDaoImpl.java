
package app.dao.impl;

import org.springframework.stereotype.Repository;

import app.dao.VendorProfileDao;
import app.repository.VendorProfileRepository;

@Repository
public class VendorProfileDaoImpl implements VendorProfileDao {

    private final VendorProfileRepository vendorProfileRepository;

    public VendorProfileDaoImpl(VendorProfileRepository vendorProfileRepository) {
        this.vendorProfileRepository = vendorProfileRepository;
    }

    @Override
    public boolean existsByEmail(String email) {
        return vendorProfileRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByVendorIdAndEmail(String vendorId, String email) {
        return vendorProfileRepository.existsByVendorIdAndEmail(
                vendorId, email
        );
    }

    @Override
    public int updateVendorProfile(String vendorId, String vendorName) {
        return vendorProfileRepository.updateVendorProfile(
                vendorId, vendorName
        );
    }
}
