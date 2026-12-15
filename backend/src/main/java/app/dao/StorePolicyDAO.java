
package app.dao;

import java.util.List;

import app.entity.StorePolicy;

public interface StorePolicyDAO {

    int save(StorePolicy policy);

    List<StorePolicy> findAll();

    StorePolicy findByPolicyId(String policyId);

    List<StorePolicy> findByVendorId(String vendorId);

    int update(StorePolicy policy);

    int deleteByPolicyId(String policyId);
}
