package com.myapp.firstiaappwithollama.service;

import com.myapp.firstiaappwithollama.entity.OrderEntity;
import com.myapp.firstiaappwithollama.repository.OrderRepository;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public OrderEntity getOrderStatus(String orderId) {
        return orderRepository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found: " + orderId)
                );
    }

    public OrderEntity cancelOrder(String orderId) {
        OrderEntity order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found: " + orderId)
                );
        if (order.getStatus().equalsIgnoreCase("Shipped")) {
            throw new RuntimeException("cannot cancel an order that has already been shipped");
        }
        order.setStatus("Cancelled");
        order.setExpectedDelivery(null);
        return orderRepository.save(order);
    }
}
