package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.BranchStatusResponse;

@Component
public class BranchStatusRowMapper
        implements RowMapper<BranchStatusResponse> {

    @Override
    public BranchStatusResponse mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        BranchStatusResponse response = new BranchStatusResponse();

        response.setBranchId(rs.getString("branch_id"));
        response.setBranchName(rs.getString("branch_name"));
        response.setBranchCode(rs.getString("branch_code"));
        response.setOperationalStatus(
                rs.getString("operational_status"));
        response.setReason(rs.getString("status_reason"));

        String status = rs.getString("operational_status");

        response.setVisibleToCustomers(
                "ACTIVE".equals(status)
                || "TEMPORARILY_CLOSED".equals(status));

        response.setAcceptingBookings(
                "ACTIVE".equals(status));

        return response;
    }
}
