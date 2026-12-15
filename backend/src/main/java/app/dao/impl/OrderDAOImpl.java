
package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.OrderDAO;
import app.entity.Order;
import app.mapper.OrderRowMapper;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class OrderDAOImpl implements OrderDAO {

    private final JdbcTemplate jdbcTemplate;
    private final OrderRowMapper rowMapper;

    @Value("${order.save}")
    private String saveQuery;

    @Value("${order.findAll}")
    private String findAllQuery;

    @Value("${order.findByOrderId}")
    private String findByOrderIdQuery;

    @Value("${order.findByVendorId}")
    private String findByVendorIdQuery;

    @Value("${order.update}")
    private String updateQuery;

    @Value("${order.delete}")
    private String deleteQuery;

    @Override
    public int save(Order order) {

        return jdbcTemplate.update(saveQuery,
                order.getOrderId(),
                order.getVendorId(),
                order.getCustomerName(),
                order.getItemCount(),
                order.getOrderDate(),
                order.getAmount(),
                order.getStatus());
    }

    @Override
    public List<Order> findAll() {
        return jdbcTemplate.query(findAllQuery, rowMapper);
    }

    @Override
    public Order findByOrderId(String orderId) {

        List<Order> orders = jdbcTemplate.query(
                findByOrderIdQuery, rowMapper, orderId);

        return orders.isEmpty() ? null : orders.get(0);
    }

    @Override
    public List<Order> findByVendorId(String vendorId) {

        return jdbcTemplate.query(
                findByVendorIdQuery, rowMapper, vendorId);
    }

    @Override
    public int update(Order order) {

        return jdbcTemplate.update(updateQuery,
                order.getVendorId(),
                order.getCustomerName(),
                order.getItemCount(),
                order.getOrderDate(),
                order.getAmount(),
                order.getStatus(),
                order.getOrderId());
    }

    @Override
    public int deleteByOrderId(String orderId) {
        return jdbcTemplate.update(deleteQuery, orderId);
    }
}
