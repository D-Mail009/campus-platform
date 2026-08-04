package com.campus.lostandfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.dto.SecondHandTransactionRequest;
import com.campus.lostandfound.dto.TransactionRateRequest;
import com.campus.lostandfound.entity.SecondHandTransaction;
import com.campus.lostandfound.service.SecondHandService;
import com.campus.lostandfound.util.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transaction")
public class TransactionController {

    private static final Logger logger = LoggerFactory.getLogger(TransactionController.class);

    @Autowired
    private SecondHandService secondHandService;

    @PostMapping
    public Result<Void> createTransaction(@RequestBody SecondHandTransactionRequest request) {
        Long buyerId = SecurityUtils.getCurrentUserId();
        secondHandService.createTransaction(buyerId, request);
        return Result.success(null);
    }

    @GetMapping("/{id}")
    public Result<SecondHandTransaction> getTransactionById(@PathVariable Long id) {
        SecondHandTransaction transaction = secondHandService.getTransactionById(id);
        return Result.success(transaction);
    }

    @PutMapping("/{id}/confirm")
    public Result<Void> confirmTransaction(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        secondHandService.confirmTransaction(userId, id);
        return Result.success(null);
    }

    @PutMapping("/{id}/cancel")
    public Result<Void> cancelTransaction(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        secondHandService.cancelTransaction(userId, id);
        return Result.success(null);
    }

    @PostMapping("/{id}/rate")
    public Result<Void> rateTransaction(
            @PathVariable Long id,
            @RequestBody TransactionRateRequest request,
            @RequestParam(defaultValue = "true") boolean isBuyer) {
        Long userId = SecurityUtils.getCurrentUserId();
        secondHandService.rateTransaction(userId, id, request, isBuyer);
        return Result.success(null);
    }

    @GetMapping("/buyer")
    public Result<Page<SecondHandTransaction>> getBuyerTransactions(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long buyerId = SecurityUtils.getCurrentUserId();
        Page<SecondHandTransaction> result = secondHandService.getBuyerTransactions(buyerId, page, size);
        return Result.success(result);
    }

    @GetMapping("/seller")
    public Result<Page<SecondHandTransaction>> getSellerTransactions(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Long sellerId = SecurityUtils.getCurrentUserId();
        Page<SecondHandTransaction> result = secondHandService.getSellerTransactions(sellerId, page, size);
        return Result.success(result);
    }
}
