package com.campus.lostandfound.controller;

import com.campus.lostandfound.dto.ExchangeRequest;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.entity.PointGoods;
import com.campus.lostandfound.entity.PointOrder;
import com.campus.lostandfound.service.PointService;
import com.campus.lostandfound.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/points")
public class PointController {

    private final PointService pointService;

    public PointController(PointService pointService) {
        this.pointService = pointService;
    }

    @GetMapping("/goods")
    public Result<List<PointGoods>> getGoods() {
        List<PointGoods> goods = pointService.getAvailableGoods();
        return Result.success(goods);
    }

    @PostMapping("/exchange")
    public Result<PointOrder> exchange(@Valid @RequestBody ExchangeRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        PointOrder order = pointService.exchangeGoods(
                userId,
                request.getGoodsId(),
                request.getAddress(),
                request.getContactName(),
                request.getContactPhone()
        );
        return Result.success(order);
    }

    @GetMapping("/orders")
    public Result<List<PointOrder>> getMyOrders() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<PointOrder> orders = pointService.getUserOrders(userId);
        return Result.success(orders);
    }
}
