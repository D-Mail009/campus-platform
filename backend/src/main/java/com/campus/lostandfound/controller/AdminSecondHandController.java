package com.campus.lostandfound.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.entity.SecondHandItem;
import com.campus.lostandfound.service.SecondHandService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/second-hand")
public class AdminSecondHandController {

    private static final Logger logger = LoggerFactory.getLogger(AdminSecondHandController.class);

    @Autowired
    private SecondHandService secondHandService;

    @GetMapping("/pending")
    public Result<Page<SecondHandItem>> getPendingItems(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<SecondHandItem> result = secondHandService.getItemList(page, size, null, null, null, null, null, "PENDING");
        return Result.success(result);
    }

    @PutMapping("/{id}/approve")
    public Result<Void> approveItem(@PathVariable Long id) {
        secondHandService.approveItem(id);
        return Result.success(null);
    }

    @PutMapping("/{id}/reject")
    public Result<Void> rejectItem(@PathVariable Long id, @RequestParam String reason) {
        secondHandService.rejectItem(id, reason);
        return Result.success(null);
    }
}
