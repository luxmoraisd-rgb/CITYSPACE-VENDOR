
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.VendorStoreDetailsDto;

@Component
public class VendorStoreDetailsRowMapper
        implements RowMapper<VendorStoreDetailsDto> {

    @Override
    public VendorStoreDetailsDto mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        VendorStoreDetailsDto dto = new VendorStoreDetailsDto();

        dto.setVendorId(rs.getString("vendor_id"));
        dto.setVendorName(rs.getString("vendor_name"));
        dto.setVendorLocation(rs.getString("vendor_location"));
        dto.setStatus(rs.getString("status"));

        return dto;
    }
}
