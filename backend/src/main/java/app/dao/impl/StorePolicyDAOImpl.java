
package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.StorePolicyDAO;
import app.entity.StorePolicy;
import app.mapper.StorePolicyRowMapper;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class StorePolicyDAOImpl implements StorePolicyDAO {

    private final JdbcTemplate jdbcTemplate;

    private final StorePolicyRowMapper rowMapper;

    @Value("${store.policy.save}")
    private String saveQuery;

    @Value("${store.policy.findAll}")
    private String findAllQuery;

    @Value("${store.policy.findByPolicyId}")
    private String findByPolicyIdQuery;

    @Value("${store.policy.findByVendorId}")
    private String findByVendorIdQuery;

    @Value("${store.policy.update}")
    private String updateQuery;

    @Value("${store.policy.delete}")
    private String deleteQuery;

    @Override
    public int save(StorePolicy policy) {

        return jdbcTemplate.update(saveQuery,
                policy.getPolicyId(),
                policy.getVendorId(),
                policy.getPolicyType(),
                policy.getPolicyTitle(),
                policy.getPolicyDescription(),
                policy.getStatus());
    }

    @Override
    public List<StorePolicy> findAll() {

        return jdbcTemplate.query(findAllQuery, rowMapper);
    }

    @Override
    public StorePolicy findByPolicyId(String policyId) {

        List<StorePolicy> policies =
                jdbcTemplate.query(findByPolicyIdQuery, rowMapper, policyId);

        return policies.isEmpty() ? null : policies.get(0);
    }

    @Override
    public List<StorePolicy> findByVendorId(String vendorId) {

        return jdbcTemplate.query(findByVendorIdQuery, rowMapper, vendorId);
    }

    @Override
    public int update(StorePolicy policy) {

        return jdbcTemplate.update(updateQuery,
                policy.getVendorId(),
                policy.getPolicyType(),
                policy.getPolicyTitle(),
                policy.getPolicyDescription(),
                policy.getStatus(),
                policy.getPolicyId());
    }

    @Override
    public int deleteByPolicyId(String policyId) {

        return jdbcTemplate.update(deleteQuery, policyId);
    }
}
