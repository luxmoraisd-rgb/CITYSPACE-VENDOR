
package app.dao;

import java.util.List;

import app.entity.Order;

public interface OrderDAO {

    int save(Order order);

    List<Order> findAll();

    Order findByOrderId(String orderId);

    List<Order> findByVendorId(String vendorId);

    int update(Order order);

    int deleteByOrderId(String orderId);
}
