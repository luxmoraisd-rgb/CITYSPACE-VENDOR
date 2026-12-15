package app.dao;

public interface VendorProfileDao {

    boolean existsByEmail(String email);

    boolean existsByVendorIdAndEmail(String vendorId, String email);

    int updateVendorProfile(String vendorId, String vendorName);
}