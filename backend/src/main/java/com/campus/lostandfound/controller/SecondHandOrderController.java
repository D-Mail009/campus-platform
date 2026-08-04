package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.CreateSecondHandOrderRequest;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.entity.SecondHandOrder;
import com.campus.lostandfound.service.SecondHandOrderService;
import com.campus.lostandfound.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 二手订单控制器
 */
@RestController
@RequestMapping("/api/second-hand-orders")
public class SecondHandOrderController {

    private final SecondHandOrderService orderService;

    public SecondHandOrderController(SecondHandOrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public Result<SecondHandOrder> createOrder(@Valid @RequestBody CreateSecondHandOrderRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        SecondHandOrder order = orderService.createOrder(userId, request);
        return Result.success(order);
    }

    @PutMapping("/{id}/confirm")
    public Result<Void> confirmReceipt(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        orderService.confirmReceipt(id, userId);
        return Result.success(null);
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        orderService.cancelOrder(id, userId);
        return Result.success(null);
    }

    @GetMapping("/my-buying")
    public Result<List<SecondHandOrder>> getMyBuyingOrders() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(orderService.getBuyerOrders(userId));
    }

    @GetMapping("/my-selling")
    public Result<List<SecondHandOrder>> getMySellingOrders() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(orderService.getSellerOrders(userId));
    }

    @GetMapping("/{id}")
    public Result<SecondHandOrder> getOrderDetail(@PathVariable Long id) {
        return Result.success(orderService.getOrderDetail(id));
    }
}
