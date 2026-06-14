package com.md.basePlatform.service;

import com.md.basePlatform.domain.Order;
import com.md.basePlatform.dto.CreateOrderDTO;
import org.springframework.data.domain.Page;

public interface OrderService {

    Order createOrder(Long userId, CreateOrderDTO createOrderDTO);

    Page<Order> getUserOrders(Long userId, int pageNum, int pageSize);

    Page<Order> getUserOrdersByStatus(Long userId, String status, int pageNum, int pageSize);

    Order getOrderById(Long orderId, Long userId);

    void cancelOrder(Long orderId, Long userId);
}