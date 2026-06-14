package com.md.basePlatform.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.md.basePlatform.domain.Order;
import com.md.basePlatform.domain.OrderItem;
import com.md.basePlatform.domain.Product;
import com.md.basePlatform.dto.CreateOrderDTO;
import com.md.basePlatform.exception.BusinessException;
import com.md.basePlatform.repository.OrderItemRepository;
import com.md.basePlatform.repository.OrderRepository;
import com.md.basePlatform.repository.ProductRepository;
import com.md.basePlatform.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class OrderServiceImpl implements OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderServiceImpl.class);
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final ObjectMapper objectMapper;

    public OrderServiceImpl(OrderRepository orderRepository, 
                           OrderItemRepository orderItemRepository,
                           ProductRepository productRepository,
                           ObjectMapper objectMapper) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productRepository = productRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public Order createOrder(Long userId, CreateOrderDTO createOrderDTO) {
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(createOrderDTO.getTotalAmount());
        order.setReceiverName(createOrderDTO.getReceiverName());
        order.setReceiverPhone(createOrderDTO.getReceiverPhone());
        order.setReceiverAddress(createOrderDTO.getReceiverAddress());
        order.setRemark(createOrderDTO.getRemark());
        order.setStatus("PENDING");

        Order savedOrder = orderRepository.save(order);

        try {
            List<Map<String, Object>> items = objectMapper.readValue(
                    createOrderDTO.getOrderItems(),
                    new TypeReference<List<Map<String, Object>>>() {}
            );

            List<OrderItem> orderItems = new ArrayList<>();
            for (Map<String, Object> item : items) {
                Long productId = Long.valueOf(item.get("productId").toString());
                Integer quantity = Integer.valueOf(item.get("quantity").toString());

                Product product = productRepository.findById(productId)
                        .orElseThrow(() -> new BusinessException("商品不存在，ID: " + productId));

                if (product.getStock() < quantity) {
                    throw new BusinessException("商品库存不足: " + product.getName());
                }

                product.setStock(product.getStock() - quantity);
                productRepository.save(product);

                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(savedOrder.getId());
                orderItem.setProductId(productId);
                orderItem.setProductName(product.getName());
                orderItem.setProductPrice(product.getPrice());
                orderItem.setQuantity(quantity);
                orderItem.setSubtotal(product.getPrice().multiply(new BigDecimal(quantity)));
                orderItems.add(orderItem);
            }

            orderItemRepository.saveAll(orderItems);
            savedOrder.setOrderItems(orderItems);

        } catch (JsonProcessingException e) {
            throw new BusinessException("订单商品数据解析失败");
        }

        log.info("订单创建成功，订单号: {}, 用户ID: {}", savedOrder.getOrderNo(), userId);
        return savedOrder;
    }

    @Override
    public Page<Order> getUserOrders(Long userId, int pageNum, int pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Order> orders = orderRepository.findByUserId(userId, pageable);
        
        for (Order order : orders.getContent()) {
            List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
            order.setOrderItems(items);
        }
        
        return orders;
    }

    @Override
    public Page<Order> getUserOrdersByStatus(Long userId, String status, int pageNum, int pageSize) {
        Pageable pageable = PageRequest.of(pageNum - 1, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Order> orders = orderRepository.findByUserIdAndStatus(userId, status, pageable);
        
        for (Order order : orders.getContent()) {
            List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
            order.setOrderItems(items);
        }
        
        return orders;
    }

    @Override
    public Order getOrderById(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));
        
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权访问该订单");
        }
        
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        order.setOrderItems(items);
        
        return order;
    }

    @Override
    @Transactional
    public void cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new BusinessException("订单不存在"));
        
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该订单");
        }
        
        if (!"PENDING".equals(order.getStatus())) {
            throw new BusinessException("订单状态不允许取消");
        }

        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        for (OrderItem item : items) {
            Product product = productRepository.findById(item.getProductId()).orElse(null);
            if (product != null) {
                product.setStock(product.getStock() + item.getQuantity());
                productRepository.save(product);
            }
        }

        order.setStatus("CANCELLED");
        orderRepository.save(order);
        log.info("订单取消成功，订单号: {}", order.getOrderNo());
    }

    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = (int) ((Math.random() * 9000) + 1000);
        return "ORD" + timestamp + random;
    }
}