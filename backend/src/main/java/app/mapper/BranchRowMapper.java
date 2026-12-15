package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.BranchResponse;

@Component
public class BranchRowMapper implements RowMapper<BranchResponse> {

    @Override
    public BranchResponse mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        BranchResponse response = new BranchResponse();

        response.setBranchId(rs.getString("branch_id"));
        response.setVendorId(rs.getString("vendor_id"));
        response.setVendorName(rs.getString("vendor_name"));

        response.setBranchName(rs.getString("branch_name"));
        response.setBranchCode(rs.getString("branch_code"));
        response.setBranchManager(rs.getString("branch_manager"));

        response.setPhoneNumber(rs.getString("phone_number"));
        response.setEmail(rs.getString("email"));
        response.setBranchType(rs.getString("branch_type"));

        response.setAddressLine1(rs.getString("address_line1"));
        response.setAddressLine2(rs.getString("address_line2"));

        response.setCity(rs.getString("city"));
        response.setState(rs.getString("state"));
        response.setPincode(rs.getString("pincode"));

        response.setStatus(rs.getString("status"));
        response.setLatitude(rs.getDouble("latitude"));
        response.setLongitude(rs.getDouble("longitude"));

        return response;
    }
}

