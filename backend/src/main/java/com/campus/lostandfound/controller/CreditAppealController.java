package com.campus.lostandfound.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.CreditAppealRequest;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.dto.ReviewRequest;
import com.campus.lostandfound.entity.CreditAppeal;
import com.campus.lostandfound.exception.BadRequestException;
import com.campus.lostandfound.exception.ForbiddenException;
import com.campus.lostandfound.exception.NotFoundException;
import com.campus.lostandfound.mapper.CreditAppealMapper;
import com.campus.lostandfound.service.CreditService;
import com.campus.lostandfound.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/credit-appeal")
public class CreditAppealController {

    private final CreditAppealMapper appealMapper;
    private final CreditService creditService;

    public CreditAppealController(CreditAppealMapper appealMapper,
                                CreditService creditService) {
        this.appealMapper = appealMapper;
        this.creditService = creditService;
    }

    @PostMapping
    public Result<CreditAppeal> createAppeal(@Valid @RequestBody CreditAppealRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();

        CreditAppeal appeal = new CreditAppeal();
        appeal.setUserId(userId);
        appeal.setReason(request.getReason());
        appeal.setEvidence(request.getEvidence());
        appeal.setStatus("PENDING");
        appeal.setCreatedAt(LocalDateTime.now());

        appealMapper.insert(appeal);
        return Result.success(appeal);
    }

    @GetMapping("/my-appeals")
    public Result<List<CreditAppeal>> getMyAppeals() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<CreditAppeal> appeals = appealMapper.selectByUserId(userId);
        return Result.success(appeals);
    }

    @GetMapping("/{id}")
    public Result<CreditAppeal> getAppealDetail(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        CreditAppeal appeal = appealMapper.selectById(id);
        if (appeal == null) {
            throw new NotFoundException("申诉记录不存在");
        }
        if (!appeal.getUserId().equals(userId)) {
            throw new ForbiddenException("无权查看他人的申诉记录");
        }
        return Result.success(appeal);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<CreditAppeal>> getPendingAppeals(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        LambdaQueryWrapper<CreditAppeal> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CreditAppeal::getStatus, "PENDING");
        wrapper.orderByDesc(CreditAppeal::getCreatedAt);
        Page<CreditAppeal> result = appealMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return Result.success(result);
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<CreditAppeal>> getAllAppeals(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        LambdaQueryWrapper<CreditAppeal> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(CreditAppeal::getStatus, status);
        }
        wrapper.orderByDesc(CreditAppeal::getCreatedAt);
        Page<CreditAppeal> result = appealMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return Result.success(result);
    }

    @PutMapping("/{id}/review")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<CreditAppeal> reviewAppeal(
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequest request) {
        CreditAppeal appeal = appealMapper.selectById(id);
        if (appeal == null) {
            throw new NotFoundException("申诉记录不存在");
        }
        if (!"PENDING".equals(appeal.getStatus())) {
            throw new BadRequestException("该申诉已被审核");
        }

        String status = request.getStatus().toUpperCase();
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            throw new BadRequestException("审核状态只能是 APPROVED 或 REJECTED");
        }

        appeal.setStatus(status);
        appeal.setReviewComment(request.getComment());
        appeal.setReviewedAt(LocalDateTime.now());

        if ("APPROVED".equals(status)) {
            creditService.addCredit(appeal.getUserId(), 20, "申诉成功补偿");
        }

        appealMapper.updateById(appeal);
        return Result.success(appeal);
    }
}
