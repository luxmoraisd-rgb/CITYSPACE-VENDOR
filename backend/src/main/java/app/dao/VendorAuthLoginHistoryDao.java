package app.dao;

import java.util.List;

import app.entity.VendorAuthLoginHistory;

public interface VendorAuthLoginHistoryDao {

    // ==========================================
    // INSERT LOGIN HISTORY
    // ==========================================

    int saveLoginHistory(VendorAuthLoginHistory loginHistory);


    // ==========================================
    // FIND LOGIN HISTORY
    // ==========================================

    List<VendorAuthLoginHistory> findByHistoryId(Long historyId);

    List<VendorAuthLoginHistory> findByVendorId(String vendorId);

    List<VendorAuthLoginHistory> findLatestByVendorId(String vendorId);

}