
package app.service;

import java.util.List;

import app.entity.Order;

public interface OrderService {

    Order createOrder(Order order);

    List<Order> getAllOrders();

    Order getOrderById(String orderId);

    List<Order> getOrdersByVendorId(String vendorId);

    Order updateOrder(String orderId, Order order);

    void deleteOrder(String orderId);
}
