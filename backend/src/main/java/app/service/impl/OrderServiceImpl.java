
package app.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import app.dao.OrderDAO;
import app.entity.Order;
import app.service.OrderService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderDAO orderDAO;

    @Override
    public Order createOrder(Order order) {

        orderDAO.save(order);

        return orderDAO.findByOrderId(order.getOrderId());
    }

    @Override
    public List<Order> getAllOrders() {
        return orderDAO.findAll();
    }

    @Override
    public Order getOrderById(String orderId) {
        return orderDAO.findByOrderId(orderId);
    }

    @Override
    public List<Order> getOrdersByVendorId(String vendorId) {
        return orderDAO.findByVendorId(vendorId);
    }

    @Override
    public Order updateOrder(String orderId, Order order) {

        order.setOrderId(orderId);

        int updated = orderDAO.update(order);

        return updated > 0
                ? orderDAO.findByOrderId(orderId)
                : null;
    }

    @Override
    public void deleteOrder(String orderId) {
        orderDAO.deleteByOrderId(orderId);
    }
}
