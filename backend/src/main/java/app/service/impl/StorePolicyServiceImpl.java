
package app.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import app.dao.StorePolicyDAO;
import app.entity.StorePolicy;
import app.service.StorePolicyService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StorePolicyServiceImpl implements StorePolicyService {

    private final StorePolicyDAO storePolicyDAO;

    @Override
    public StorePolicy createPolicy(StorePolicy policy) {

        storePolicyDAO.save(policy);

        return storePolicyDAO.findByPolicyId(policy.getPolicyId());
    }

    @Override
    public List<StorePolicy> getAllPolicies() {

        return storePolicyDAO.findAll();
    }

    @Override
    public StorePolicy getPolicyById(String policyId) {

        return storePolicyDAO.findByPolicyId(policyId);
    }

    @Override
    public List<StorePolicy> getPoliciesByVendorId(String vendorId) {

        return storePolicyDAO.findByVendorId(vendorId);
    }

    @Override
    public StorePolicy updatePolicy(String policyId, StorePolicy policy) {

        StorePolicy existing =
                storePolicyDAO.findByPolicyId(policyId);

        if (existing == null) {
            return null;
        }

        policy.setPolicyId(policyId);
        storePolicyDAO.update(policy);

        return storePolicyDAO.findByPolicyId(policyId);
    }

    @Override
    public boolean deletePolicy(String policyId) {

        return storePolicyDAO.deleteByPolicyId(policyId) > 0;
    }
}
