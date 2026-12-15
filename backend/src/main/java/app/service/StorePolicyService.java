
package app.service;

import java.util.List;

import app.entity.StorePolicy;

public interface StorePolicyService {

    StorePolicy createPolicy(StorePolicy policy);

    List<StorePolicy> getAllPolicies();

    StorePolicy getPolicyById(String policyId);

    List<StorePolicy> getPoliciesByVendorId(String vendorId);

    StorePolicy updatePolicy(String policyId, StorePolicy policy);

    boolean deletePolicy(String policyId);
}
