package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.response.CustomerGrowthResponse;

@Component
public class CustomerMonthlyRowMapper implements RowMapper<CustomerGrowthResponse> {

    @Override
    public CustomerGrowthResponse mapRow(ResultSet rs, int rowNum) throws SQLException {
        CustomerGrowthResponse response = new CustomerGrowthResponse();
        try { response.setPeriod(rs.getString("period")); } catch (Exception ignored) {}
        try { response.setTotalCustomers(rs.getInt("total_customers")); } catch (Exception ignored) {}
        try { response.setNewCustomers(rs.getInt("new_customers")); } catch (Exception ignored) {}
        try { response.setRepeatCustomers(rs.getInt("repeat_customers")); } catch (Exception ignored) {}
        try { response.setPreviousCustomers(rs.getInt("previous_customers")); } catch (Exception ignored) {}
        try { response.setRetentionRate(rs.getDouble("retention_rate")); } catch (Exception ignored) {}
        try { response.setGrowthRate(rs.getDouble("growth_rate")); } catch (Exception ignored) {}
        return response;
    }
}
