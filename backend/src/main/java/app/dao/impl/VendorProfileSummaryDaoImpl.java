package app.dao.impl;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import app.dao.VendorProfileSummaryDao;
import app.repository.VendorProfileSummaryRepository;

@Repository
public class VendorProfileSummaryDaoImpl implements VendorProfileSummaryDao {

    private final VendorProfileSummaryRepository repository;

    public VendorProfileSummaryDaoImpl(
            VendorProfileSummaryRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Map<String, Object>> getLatestKyc(String vendorId) {
        return repository.getLatestKyc(vendorId);
    }

    @Override
    public List<Map<String, Object>> getLatestGst(String vendorId) {
        return repository.getLatestGst(vendorId);
    }

    @Override
    public List<Map<String, Object>> getLatestBank(String vendorId) {
        return repository.getLatestBank(vendorId);
    }
}