
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import app.dto.CustomerMonthlyCount;

public class CustomerMonthlyCountRowMapper
        implements RowMapper<CustomerMonthlyCount> {

    @Override
    public CustomerMonthlyCount mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        CustomerMonthlyCount response = new CustomerMonthlyCount();

        response.setYear(rs.getInt("year"));
        response.setMonthNumber(rs.getInt("monthNumber"));
        response.setTotalCustomers(rs.getLong("totalCustomers"));

        return response;
    }
}
