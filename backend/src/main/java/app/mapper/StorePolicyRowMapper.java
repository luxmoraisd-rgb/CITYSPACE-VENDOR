
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.StorePolicy;

@Component
public class StorePolicyRowMapper implements RowMapper<StorePolicy> {

    @Override
    public StorePolicy mapRow(ResultSet rs, int rowNum) throws SQLException {

        StorePolicy policy = new StorePolicy();

        policy.setPolicyId(rs.getString("policy_id"));
        policy.setVendorId(rs.getString("vendor_id"));
        policy.setPolicyType(rs.getString("policy_type"));
        policy.setPolicyTitle(rs.getString("policy_title"));
        policy.setPolicyDescription(rs.getString("policy_description"));
        policy.setStatus(rs.getString("status"));

        if (rs.getTimestamp("created_at") != null) {
            policy.setCreatedAt(
                rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        if (rs.getTimestamp("updated_at") != null) {
            policy.setUpdatedAt(
                rs.getTimestamp("updated_at").toLocalDateTime()
            );
        }

        return policy;
    }
}
