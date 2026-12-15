
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.Order;

@Component
public class OrderRowMapper implements RowMapper<Order> {

    @Override
    public Order mapRow(ResultSet rs, int rowNum) throws SQLException {

        Order order = new Order();

        order.setOrderId(rs.getString("order_id"));
        order.setVendorId(rs.getString("vendor_id"));
        order.setCustomerName(rs.getString("customer_name"));
        order.setItemCount(rs.getInt("item_count"));

        if (rs.getDate("order_date") != null) {
            order.setOrderDate(
                rs.getDate("order_date").toLocalDate()
            );
        }

        order.setAmount(rs.getBigDecimal("amount"));
        order.setStatus(rs.getString("status"));

        if (rs.getTimestamp("created_at") != null) {
            order.setCreatedAt(
                rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        return order;
    }
}
