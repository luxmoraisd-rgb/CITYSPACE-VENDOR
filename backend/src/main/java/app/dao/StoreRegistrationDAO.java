package app.dao;

import java.util.List;
import java.util.Optional;

import app.entity.StoreRegistration;

public interface StoreRegistrationDAO {

    int save(StoreRegistration store);

    List<StoreRegistration> findAll();

    Optional<StoreRegistration> findByVendorId(String vendorId);

    int update(StoreRegistration store);

    int deleteByVendorId(String vendorId);
}