package com.campus.lostandfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.dto.SecondHandItemRequest;
import com.campus.lostandfound.dto.SecondHandTransactionRequest;
import com.campus.lostandfound.dto.TransactionRateRequest;
import com.campus.lostandfound.entity.NotificationType;
import com.campus.lostandfound.entity.SecondHandItem;
import com.campus.lostandfound.entity.SecondHandTransaction;
import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.exception.BadRequestException;
import com.campus.lostandfound.exception.NotFoundException;
import com.campus.lostandfound.mapper.UserMapper;
import com.campus.lostandfound.service.NotificationService;
import com.campus.lostandfound.service.SecondHandService;
import com.campus.lostandfound.util.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/second-hand")
public class SecondHandController {

    private static final Logger logger = LoggerFactory.getLogger(SecondHandController.class);

    @Autowired
    private SecondHandService secondHandService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserMapper userMapper;

    @PostMapping
    public Result<SecondHandItem> createItem(@RequestBody SecondHandItemRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        SecondHandItem item = secondHandService.createItem(userId, request);
        return Result.success(item);
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam String status) {
        Long userId = SecurityUtils.getCurrentUserId();
        if ("OFF_SHELF".equals(status)) {
            secondHandService.offShelfItem(userId, id);
        }
        return Result.success(null);
    }

    @PostMapping("/{id}/images")
    public Result<List<String>> uploadImages(@PathVariable Long id, @RequestParam("images") MultipartFile[] images) {
        Long userId = SecurityUtils.getCurrentUserId();
        try {
            List<byte[]> imageBytes = new java.util.ArrayList<>();
            for (MultipartFile file : images) {
                imageBytes.add(file.getBytes());
            }
            List<String> imageUrls = secondHandService.uploadImages(id, imageBytes);
            return Result.success(imageUrls);
        } catch (Exception e) {
            throw new BadRequestException("图片上传失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public Result<Void> updateItem(@PathVariable Long id, @RequestBody SecondHandItemRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        secondHandService.updateItem(userId, id, request);
        return Result.success(null);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteItem(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        secondHandService.deleteItem(userId, id);
        return Result.success(null);
    }

    @GetMapping("/{id}")
    public Result<SecondHandItem> getItemById(@PathVariable Long id) {
        SecondHandItem item = secondHandService.getItemById(id);
        return Result.success(item);
    }

    @GetMapping
    public Result<Page<SecondHandItem>> getItemList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String priceMin,
            @RequestParam(required = false) String priceMax,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String status) {
        Page<SecondHandItem> result = secondHandService.getItemList(page, size, category, keyword, priceMin, priceMax,
                sortBy, status);
        return Result.success(result);
    }

    @GetMapping("/search")
    public Result<Page<SecondHandItem>> searchItems(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<SecondHandItem> result = secondHandService.searchItems(keyword, page, size);
        return Result.success(result);
    }

    @PostMapping("/{id}/publish")
    public Result<Void> publishItem(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        secondHandService.publishItem(userId, id);
        return Result.success(null);
    }

    @PostMapping("/{id}/off-shelf")
    public Result<Void> offShelfItem(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        secondHandService.offShelfItem(userId, id);
        return Result.success(null);
    }

    @PostMapping("/{id}/favorite")
    public Result<Void> addFavorite(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        secondHandService.addFavorite(userId, id);
        return Result.success(null);
    }

    @DeleteMapping("/{id}/favorite")
    public Result<Void> removeFavorite(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        secondHandService.removeFavorite(userId, id);
        return Result.success(null);
    }

    @GetMapping("/favorites")
    public Result<List<Long>> getUserFavorites() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<Long> favorites = secondHandService.getUserFavorites(userId);
        return Result.success(favorites);
    }

    @GetMapping("/{id}/is-favorited")
    public Result<Boolean> isFavorited(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        boolean favorited = secondHandService.isFavorited(userId, id);
        return Result.success(favorited);
    }

    @GetMapping("/favorites/items")
    public Result<Page<SecondHandItem>> getFavoriteItems(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "12") Integer size) {
        Long userId = SecurityUtils.getCurrentUserId();
        Page<SecondHandItem> result = secondHandService.getFavoriteItems(userId, page, size);
        return Result.success(result);
    }

    @PostMapping("/{id}/contact")
    public Result<Void> contactSeller(@PathVariable Long id) {
        Long buyerId = SecurityUtils.getCurrentUserId();
        SecondHandItem item = secondHandService.getItemById(id);

        if (item == null) {
            throw new NotFoundException("商品不存在");
        }

        if (item.getUserId().equals(buyerId)) {
            throw new BadRequestException("不能联系自己发布的商品");
        }

        User buyer = userMapper.selectById(buyerId);
        String buyerName = buyer != null ? buyer.getName() : "未知用户";

        String title = "商品联系通知";
        String content = String.format("买家%s对您的商品\"%s\"感兴趣，想要联系您！",
                buyerName, item.getTitle());

        notificationService.sendNotification(
                item.getUserId(),
                NotificationType.SECOND_HAND_CONTACT.name(),
                title,
                content);

        return Result.success("已成功发送联系通知给卖家！", null);
    }
}
