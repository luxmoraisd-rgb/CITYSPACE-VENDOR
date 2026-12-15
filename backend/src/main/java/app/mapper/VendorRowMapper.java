package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.Vendor;

@Component
public class VendorRowMapper implements RowMapper<Vendor> {

    @Override
    public Vendor mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        Vendor vendor = new Vendor();

        vendor.setVendorId(rs.getString("vendor_id"));
        vendor.setFirstName(rs.getString("first_name"));
        vendor.setLastName(rs.getString("last_name"));
        vendor.setVendorName(rs.getString("vendor_name"));
        vendor.setVendorEmail(rs.getString("vendor_email"));
        vendor.setStatus(rs.getString("status"));

        return vendor;
    }
}