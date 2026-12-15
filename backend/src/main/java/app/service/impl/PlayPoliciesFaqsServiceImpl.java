package app.service.impl;

import org.springframework.stereotype.Service;

import app.dao.PlayPoliciesFaqsDao;
import app.dto.PlayPoliciesFaqsRequest;
import app.dto.PlayPoliciesFaqsResponse;
import app.service.PlayPoliciesFaqsService;

@Service
public class PlayPoliciesFaqsServiceImpl
        implements PlayPoliciesFaqsService {

    private final PlayPoliciesFaqsDao dao;

    public PlayPoliciesFaqsServiceImpl(PlayPoliciesFaqsDao dao) {
        this.dao = dao;
    }

    @Override
    public int savePolicies(PlayPoliciesFaqsRequest request) {

        if (request == null
                || request.getVendorId() == null
                || request.getVendorId().isBlank()) {
            throw new IllegalArgumentException("Vendor ID is required");
        }

        return dao.savePolicies(request);
    }

    @Override
    public PlayPoliciesFaqsResponse getPolicies(String vendorId) {

        if (vendorId == null || vendorId.isBlank()) {
            throw new IllegalArgumentException("Vendor ID is required");
        }

        return dao.getPolicies(vendorId);
    }
}