package com.campus.lostandfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.CreateRentalOrderRequest;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.entity.RentalItem;
import com.campus.lostandfound.entity.RentalOrder;
import com.campus.lostandfound.service.RentalService;
import com.campus.lostandfound.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 租赁控制器
 */
@RestController
@RequestMapping("/api/rental")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @GetMapping("/items")
    public Result<Page<RentalItem>> listItems(@RequestParam(defaultValue = "1") int page,
                                               @RequestParam(defaultValue = "10") int size) {
        return Result.success(rentalService.listAvailable(page, size));
    }

    @GetMapping("/items/my")
    public Result<List<RentalItem>> getMyItems() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(rentalService.getMyItems(userId));
    }

    @GetMapping("/items/{id}")
    public Result<RentalItem> getItemDetail(@PathVariable Long id) {
        return Result.success(rentalService.getItemDetail(id));
    }

    @PostMapping("/items")
    public Result<RentalItem> publishItem(@Valid @RequestBody RentalItem item) {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(rentalService.publishItem(userId, item));
    }

    @PostMapping("/orders")
    public Result<RentalOrder> createRentalOrder(@Valid @RequestBody CreateRentalOrderRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(rentalService.createOrder(userId, request));
    }

    @PutMapping("/orders/{id}/return")
    public Result<RentalOrder> returnItem(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(rentalService.processReturn(id, userId));
    }

    @PutMapping("/orders/{id}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        rentalService.cancelOrder(id, userId);
        return Result.success(null);
    }

    @GetMapping("/orders/my-rentals")
    public Result<List<RentalOrder>> getMyRentalOrders() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(rentalService.getMyRentalOrders(userId));
    }

    @GetMapping("/orders/my-ownings")
    public Result<List<RentalOrder>> getMyOwnerOrders() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(rentalService.getMyOwnerOrders(userId));
    }
}
