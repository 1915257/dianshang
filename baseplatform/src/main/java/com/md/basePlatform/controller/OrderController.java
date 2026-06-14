package com.md.basePlatform.controller;

import com.md.basePlatform.common.PageInfo;
import com.md.basePlatform.common.Result;
import com.md.basePlatform.domain.Order;
import com.md.basePlatform.dto.CreateOrderDTO;
import com.md.basePlatform.service.AuthService;
import com.md.basePlatform.service.OrderService;
import com.md.basePlatform.utils.JwtUtils;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);
    private final OrderService orderService;
    private final AuthService authService;
    private final JwtUtils jwtUtils;

    public OrderController(OrderService orderService, AuthService authService, JwtUtils jwtUtils) {
        this.orderService = orderService;
        this.authService = authService;
        this.jwtUtils = jwtUtils;
    }

    @PostMapping("/create")
    public Result<Order> createOrder(
            @Valid @RequestBody CreateOrderDTO createOrderDTO,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        Long userId = extractUserId(token);
        log.info("创建订单请求，用户ID: {}", userId);
        Order order = orderService.createOrder(userId, createOrderDTO);
        return Result.success(order, "订单创建成功");
    }

    @GetMapping("/list")
    public Result<List<Order>> getUserOrders(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        Long userId = extractUserId(token);
        log.info("查询用户订单列表，用户ID: {}, 状态: {}", userId, status);
        
        Page<Order> page;
        if (status != null && !status.isEmpty()) {
            page = orderService.getUserOrdersByStatus(userId, status, pageNum, pageSize);
        } else {
            page = orderService.getUserOrders(userId, pageNum, pageSize);
        }
        
        PageInfo<Order> pageInfo = PageInfo.of(page.getContent(), page.getTotalElements(), pageNum, pageSize);
        return Result.successList(page.getContent(), pageInfo, "查询成功");
    }

    @GetMapping("/{id}")
    public Result<Order> getOrderById(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        Long userId = extractUserId(token);
        log.info("查询订单详情，订单ID: {}, 用户ID: {}", id, userId);
        Order order = orderService.getOrderById(id, userId);
        return Result.success(order, "查询成功");
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancelOrder(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String token) {
        
        Long userId = extractUserId(token);
        log.info("取消订单，订单ID: {}, 用户ID: {}", id, userId);
        orderService.cancelOrder(id, userId);
        return Result.success(null, "订单取消成功");
    }

    private Long extractUserId(String token) {
        if (token == null || token.isEmpty()) {
            throw new com.md.basePlatform.exception.BusinessException("请先登录");
        }
        String actualToken = token.startsWith("Bearer ") ? token.substring(7) : token;
        return jwtUtils.getUserIdFromToken(actualToken);
    }
}