package app.dao;

import java.util.List;
import java.util.Map;

public interface VendorProfileSummaryDao {

    List<Map<String, Object>> getLatestKyc(String vendorId);

    List<Map<String, Object>> getLatestGst(String vendorId);

    List<Map<String, Object>> getLatestBank(String vendorId);
}