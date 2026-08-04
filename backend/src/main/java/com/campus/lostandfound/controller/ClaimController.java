package com.campus.lostandfound.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.ClaimRequestDto;
import com.campus.lostandfound.dto.Result;
import com.campus.lostandfound.dto.ReviewRequest;
import com.campus.lostandfound.entity.ClaimRequest;
import com.campus.lostandfound.entity.ItemPost;
import com.campus.lostandfound.exception.BadRequestException;
import com.campus.lostandfound.exception.ForbiddenException;
import com.campus.lostandfound.exception.NotFoundException;
import com.campus.lostandfound.mapper.ClaimRequestMapper;
import com.campus.lostandfound.mapper.ItemPostMapper;
import com.campus.lostandfound.service.CreditService;
import com.campus.lostandfound.service.NotificationService;
import com.campus.lostandfound.util.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimRequestMapper claimMapper;
    private final ItemPostMapper itemPostMapper;
    private final CreditService creditService;
    private final NotificationService notificationService;

    public ClaimController(ClaimRequestMapper claimMapper,
                        ItemPostMapper itemPostMapper,
                        CreditService creditService,
                        NotificationService notificationService) {
        this.claimMapper = claimMapper;
        this.itemPostMapper = itemPostMapper;
        this.creditService = creditService;
        this.notificationService = notificationService;
    }

    @PostMapping
    public Result<ClaimRequest> createClaim(@Valid @RequestBody ClaimRequestDto request) {
        Long userId = SecurityUtils.getCurrentUserId();

        ItemPost post = itemPostMapper.selectById(request.getPostId());
        if (post == null) {
            throw new NotFoundException("物品不存在");
        }

        if (!"FOUND".equals(post.getType())) {
            throw new BadRequestException("只能认领拾物物品");
        }

        if ("RESOLVED".equals(post.getStatus())) {
            throw new BadRequestException("该物品已被认领");
        }

        LambdaQueryWrapper<ClaimRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClaimRequest::getPostId, request.getPostId())
               .eq(ClaimRequest::getRequesterId, userId)
               .eq(ClaimRequest::getStatus, "PENDING");
        if (claimMapper.selectCount(wrapper) > 0) {
            throw new BadRequestException("您已提交过该物品的认领申请");
        }

        ClaimRequest claim = new ClaimRequest();
        claim.setPostId(request.getPostId());
        claim.setRequesterId(userId);
        claim.setReason(request.getReason());
        claim.setIdCardImage(request.getIdCardImage());
        claim.setContactMethod(request.getContactMethod());
        claim.setStatus("PENDING");
        claim.setCreatedAt(LocalDateTime.now());

        claimMapper.insert(claim);
        return Result.success(claim);
    }

    @GetMapping("/my-claims")
    public Result<List<ClaimRequest>> getMyClaims() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<ClaimRequest> claims = claimMapper.selectByRequesterId(userId);
        return Result.success(claims);
    }

    @GetMapping("/my-claims/detail")
    public Result<List<Map<String, Object>>> getMyClaimsWithDetail() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<ClaimRequest> claims = claimMapper.selectByRequesterId(userId);

        List<Map<String, Object>> result = claims.stream().map(claim -> {
            Map<String, Object> map = new HashMap<>();
            map.put("claim", claim);
            ItemPost post = itemPostMapper.selectById(claim.getPostId());
            map.put("post", post);
            return map;
        }).toList();

        return Result.success(result);
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<ClaimRequest>> getPendingClaims(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize) {
        LambdaQueryWrapper<ClaimRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClaimRequest::getStatus, "PENDING");
        wrapper.orderByDesc(ClaimRequest::getCreatedAt);
        Page<ClaimRequest> result = claimMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return Result.success(result);
    }

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<ClaimRequest>> getAllClaims(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        LambdaQueryWrapper<ClaimRequest> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(ClaimRequest::getStatus, status);
        }
        wrapper.orderByDesc(ClaimRequest::getCreatedAt);
        Page<ClaimRequest> result = claimMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return Result.success(result);
    }

    @GetMapping("/admin/all/detail")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<Page<Map<String, Object>>> getAllClaimsWithDetail(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        LambdaQueryWrapper<ClaimRequest> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(ClaimRequest::getStatus, status);
        }
        wrapper.orderByDesc(ClaimRequest::getCreatedAt);
        Page<ClaimRequest> pageResult = claimMapper.selectPage(new Page<>(page, pageSize), wrapper);

        List<Map<String, Object>> result = pageResult.getRecords().stream().map(claim -> {
            Map<String, Object> map = new HashMap<>();
            map.put("claim", claim);
            ItemPost post = itemPostMapper.selectById(claim.getPostId());
            map.put("post", post);
            return map;
        }).toList();

        Page<Map<String, Object>> mapPage = new Page<>(pageResult.getCurrent(), pageResult.getSize(), pageResult.getTotal());
        mapPage.setRecords(result);
        return Result.success(mapPage);
    }

    @PutMapping("/{id}/review")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<ClaimRequest> reviewClaim(
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequest request) {
        ClaimRequest claim = claimMapper.selectById(id);
        if (claim == null) {
            throw new NotFoundException("认领申请不存在");
        }
        if (!"PENDING".equals(claim.getStatus())) {
            throw new BadRequestException("该申请已被审核");
        }

        String status = request.getStatus().toUpperCase();
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            throw new BadRequestException("审核状态只能是 APPROVED 或 REJECTED");
        }

        claim.setStatus(status);
        claim.setReviewComment(request.getComment());
        claim.setReviewedAt(LocalDateTime.now());

        if ("APPROVED".equals(status)) {
            ItemPost post = itemPostMapper.selectById(claim.getPostId());
            if (post != null && !"RESOLVED".equals(post.getStatus())) {
                post.setStatus("RESOLVED");
                post.setClaimantId(claim.getRequesterId());
                post.setResolvedAt(LocalDateTime.now());
                itemPostMapper.updateById(post);

                creditService.addCredit(post.getUserId(), 50, "物品被成功认领");

                notificationService.sendNotification(
                        post.getUserId(),
                        "CLAIM_APPROVED",
                        "认领审核通过",
                        "您捡到的【" + post.getItemName() + "】已被管理员审核通过，恭喜获得50积分奖励！"
                );

                notificationService.sendNotification(
                        claim.getRequesterId(),
                        "CLAIM_APPROVED",
                        "认领审核通过",
                        "您申请的【" + post.getItemName() + "】认领已通过，请联系拾物者领取。"
                );
            }
        } else {
            notificationService.sendNotification(
                    claim.getRequesterId(),
                    "CLAIM_REJECTED",
                    "认领审核拒绝",
                    "您申请的【物品】认领未通过，原因：" + request.getComment()
            );
        }

        claimMapper.updateById(claim);
        return Result.success(claim);
    }
}
