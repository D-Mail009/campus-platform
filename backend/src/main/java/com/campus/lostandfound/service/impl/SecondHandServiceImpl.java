package com.campus.lostandfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.SecondHandItemRequest;
import com.campus.lostandfound.dto.SecondHandTransactionRequest;
import com.campus.lostandfound.dto.TransactionRateRequest;
import com.campus.lostandfound.entity.*;
import com.campus.lostandfound.exception.BusinessException;
import com.campus.lostandfound.exception.NotFoundException;
import com.campus.lostandfound.mapper.*;
import com.campus.lostandfound.service.BaiduAIService;
import com.campus.lostandfound.service.SecondHandService;
import com.campus.lostandfound.service.FileStorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
public class SecondHandServiceImpl implements SecondHandService {

    private static final Logger logger = LoggerFactory.getLogger(SecondHandServiceImpl.class);

    @Autowired
    private SecondHandItemMapper itemMapper;

    @Autowired
    private SecondHandImageMapper imageMapper;

    @Autowired
    private SecondHandTransactionMapper transactionMapper;

    @Autowired
    private SecondHandFavoriteMapper favoriteMapper;

    @Autowired
    private BaiduAIService baiduAIService;

    @Autowired
    private FileStorageService fileStorageService;

    @Override
    @Transactional
    @CacheEvict(value = "items", allEntries = true)
    public SecondHandItem createItem(Long userId, SecondHandItemRequest request) {
        logger.info("创建二手商品，用户ID：{}，标题：{}", userId, request.getTitle());

        SecondHandItem item = new SecondHandItem();
        item.setUserId(userId);
        item.setTitle(request.getTitle());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setOriginalPrice(request.getOriginalPrice());
        item.setCategory(request.getCategory());
        item.setCondition(request.getCondition());
        item.setTradeMode(request.getTradeMode() != null ? request.getTradeMode() : "BOTH");
        item.setLocation(request.getLocation());
        item.setViewCount(0);
        item.setFavoriteCount(0);
        item.setStatus("PENDING");
        item.setCreatedAt(LocalDateTime.now());

        itemMapper.insert(item);

        logger.info("商品创建成功，ID：{}", item.getId());
        return item;
    }

    @Override
    @Transactional
    @CacheEvict(value = "items", allEntries = true)
    public void updateItem(Long userId, Long itemId, SecondHandItemRequest request) {
        logger.info("更新二手商品，用户ID：{}，商品ID：{}", userId, itemId);

        SecondHandItem item = itemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException("商品不存在");
        }
        if (!item.getUserId().equals(userId)) {
            throw new BusinessException("无权限修改此商品");
        }
        if (!"PENDING".equals(item.getStatus()) && !"PUBLISHED".equals(item.getStatus())) {
            throw new BusinessException("该状态不允许修改");
        }

        item.setTitle(request.getTitle());
        item.setDescription(request.getDescription());
        item.setPrice(request.getPrice());
        item.setOriginalPrice(request.getOriginalPrice());
        item.setCategory(request.getCategory());
        item.setCondition(request.getCondition());
        item.setTradeMode(request.getTradeMode());
        item.setLocation(request.getLocation());
        item.setUpdatedAt(LocalDateTime.now());

        itemMapper.updateById(item);
        logger.info("商品更新成功，ID：{}", itemId);
    }

    @Override
    @Transactional
    @CacheEvict(value = "items", allEntries = true)
    public void deleteItem(Long userId, Long itemId) {
        logger.info("删除二手商品，用户ID：{}，商品ID：{}", userId, itemId);

        SecondHandItem item = itemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException("商品不存在");
        }
        if (!item.getUserId().equals(userId)) {
            throw new BusinessException("无权限删除此商品");
        }

        QueryWrapper<SecondHandImage> imageQuery = new QueryWrapper<>();
        imageQuery.eq("item_id", itemId);
        imageMapper.delete(imageQuery);

        QueryWrapper<SecondHandFavorite> favoriteQuery = new QueryWrapper<>();
        favoriteQuery.eq("item_id", itemId);
        favoriteMapper.delete(favoriteQuery);

        itemMapper.deleteById(itemId);
        logger.info("商品删除成功，ID：{}", itemId);
    }

    @Override
    @Cacheable(value = "items", key = "#itemId")
    public SecondHandItem getItemById(Long itemId) {
        SecondHandItem item = itemMapper.selectById(itemId);
        if (item == null) {
            throw new NotFoundException("商品不存在");
        }
        item.setViewCount(item.getViewCount() + 1);
        itemMapper.updateById(item);

        QueryWrapper<SecondHandImage> imageQuery = new QueryWrapper<>();
        imageQuery.eq("item_id", itemId);
        imageQuery.orderByAsc("sort_order");
        List<SecondHandImage> images = imageMapper.selectList(imageQuery);
        if (images != null && !images.isEmpty()) {
            String imageUrls = images.stream()
                    .map(SecondHandImage::getImageUrl)
                    .collect(Collectors.joining(","));
            item.setImages(imageUrls);
        }
        return item;
    }

    @Override
    @Cacheable(value = "items", key = "'list:' + #page + ':' + #size + ':' + #category + ':' + #keyword + ':' + #sortBy")
    public Page<SecondHandItem> getItemList(Integer page, Integer size, String category, String keyword,
            String priceMin, String priceMax, String sortBy, String status) {
        Page<SecondHandItem> pageParam = new Page<>(page, size);
        QueryWrapper<SecondHandItem> queryWrapper = new QueryWrapper<>();

        if (status != null && !status.isEmpty()) {
            queryWrapper.eq("status", status);
        } else {
            queryWrapper.eq("status", "PUBLISHED");
        }

        if (category != null && !category.isEmpty()) {
            queryWrapper.eq("category", category);
        }

        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.and(w -> w.like("title", keyword).or().like("description", keyword));
        }

        if (priceMin != null && !priceMin.isEmpty()) {
            queryWrapper.ge("price", new BigDecimal(priceMin));
        }

        if (priceMax != null && !priceMax.isEmpty()) {
            queryWrapper.le("price", new BigDecimal(priceMax));
        }

        if ("price_asc".equals(sortBy)) {
            queryWrapper.orderByAsc("price");
        } else if ("price_desc".equals(sortBy)) {
            queryWrapper.orderByDesc("price");
        } else if ("hot".equals(sortBy)) {
            queryWrapper.orderByDesc("view_count", "favorite_count");
        } else {
            queryWrapper.orderByDesc("created_at");
        }

        Page<SecondHandItem> resultPage = itemMapper.selectPage(pageParam, queryWrapper);

        if (resultPage.getRecords() != null && !resultPage.getRecords().isEmpty()) {
            List<Long> itemIds = resultPage.getRecords().stream()
                    .map(SecondHandItem::getId)
                    .collect(Collectors.toList());

            QueryWrapper<SecondHandImage> imageQuery = new QueryWrapper<>();
            imageQuery.in("item_id", itemIds);
            imageQuery.orderByAsc("sort_order");
            List<SecondHandImage> allImages = imageMapper.selectList(imageQuery);

            Map<Long, List<SecondHandImage>> imageMap = allImages.stream()
                    .collect(Collectors.groupingBy(SecondHandImage::getItemId));

            for (SecondHandItem item : resultPage.getRecords()) {
                List<SecondHandImage> images = imageMap.get(item.getId());
                if (images != null && !images.isEmpty()) {
                    String imageUrls = images.stream()
                            .map(SecondHandImage::getImageUrl)
                            .collect(Collectors.joining(","));
                    item.setImages(imageUrls);
                }
            }
        }

        return resultPage;
    }

    @Override
    public Page<SecondHandItem> searchItems(String keyword, Integer page, Integer size) {
        return getItemList(page, size, null, keyword, null, null, null, null);
    }

    @Override
    @Transactional
    public void publishItem(Long userId, Long itemId) {
        logger.info("发布商品，用户ID：{}，商品ID：{}", userId, itemId);

        SecondHandItem item = itemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException("商品不存在");
        }
        if (!item.getUserId().equals(userId)) {
            throw new BusinessException("无权限操作此商品");
        }
        if (!"PENDING".equals(item.getStatus()) && !"OFF_SHELF".equals(item.getStatus())) {
            throw new BusinessException("该状态不允许发布");
        }

        item.setStatus("PUBLISHED");
        item.setPublishedAt(LocalDateTime.now());
        item.setUpdatedAt(LocalDateTime.now());
        itemMapper.updateById(item);

        logger.info("商品发布成功，ID：{}", itemId);
    }

    @Override
    @Transactional
    @CacheEvict(value = "items", allEntries = true)
    public void offShelfItem(Long userId, Long itemId) {
        logger.info("下架商品，用户ID：{}，商品ID：{}", userId, itemId);

        SecondHandItem item = itemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException("商品不存在");
        }
        if (!item.getUserId().equals(userId)) {
            throw new BusinessException("无权限操作此商品");
        }

        item.setStatus("OFF_SHELF");
        item.setUpdatedAt(LocalDateTime.now());
        itemMapper.updateById(item);

        logger.info("商品下架成功，ID：{}", itemId);
    }

    @Override
    @Transactional
    @CacheEvict(value = "items", allEntries = true)
    public void approveItem(Long itemId) {
        logger.info("审核通过商品，ID：{}", itemId);

        SecondHandItem item = itemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException("商品不存在");
        }

        item.setStatus("PUBLISHED");
        item.setPublishedAt(LocalDateTime.now());
        item.setUpdatedAt(LocalDateTime.now());
        itemMapper.updateById(item);

        logger.info("商品审核通过，ID：{}", itemId);
    }

    @Override
    @Transactional
    @CacheEvict(value = "items", allEntries = true)
    public void rejectItem(Long itemId, String reason) {
        logger.info("审核拒绝商品，ID：{}，原因：{}", itemId, reason);

        SecondHandItem item = itemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException("商品不存在");
        }

        item.setStatus("REJECTED");
        item.setRejectReason(reason);
        item.setUpdatedAt(LocalDateTime.now());
        itemMapper.updateById(item);

        logger.info("商品审核拒绝，ID：{}", itemId);
    }

    @Override
    @Transactional
    @CacheEvict(value = "items", key = "#itemId")
    public List<String> uploadImages(Long itemId, List<byte[]> images) throws Exception {
        logger.info("上传商品图片，商品ID：{}，数量：{}", itemId, images.size());

        List<String> recognitionResults = new ArrayList<>();
        List<Long> imageIds = new ArrayList<>();

        for (int i = 0; i < images.size(); i++) {
            byte[] imageBytes = images.get(i);

            String imageUrl = fileStorageService.uploadFile(imageBytes, "second_hand", itemId);

            SecondHandImage image = new SecondHandImage();
            image.setItemId(itemId);
            image.setImageUrl(imageUrl);
            image.setSortOrder(i);
            image.setCreatedAt(LocalDateTime.now());
            image.setRecognitionResult("识别中...");
            recognitionResults.add("识别中...");

            imageMapper.insert(image);
            imageIds.add(image.getId());
        }

        for (int i = 0; i < images.size(); i++) {
            final Long imageId = imageIds.get(i);
            final byte[] imageBytes = images.get(i);
            final int index = i;

            CompletableFuture.runAsync(() -> {
                try {
                    String result = baiduAIService.recognizeImageContent(imageBytes);
                    SecondHandImage updateImage = imageMapper.selectById(imageId);
                    if (updateImage != null) {
                        updateImage.setRecognitionResult(result);
                        imageMapper.updateById(updateImage);
                    }
                } catch (Exception e) {
                    logger.warn("图片识别失败：{}", e.getMessage());
                    SecondHandImage updateImage = imageMapper.selectById(imageId);
                    if (updateImage != null) {
                        updateImage.setRecognitionResult("识别失败");
                        imageMapper.updateById(updateImage);
                    }
                }
            });
        }

        logger.info("商品图片上传成功，商品ID：{}", itemId);
        return recognitionResults;
    }

    @Override
    @Transactional
    public void createTransaction(Long buyerId, SecondHandTransactionRequest request) {
        logger.info("创建交易，买家ID：{}，商品ID：{}", buyerId, request.getItemId());

        SecondHandItem item = itemMapper.selectById(request.getItemId());
        if (item == null) {
            throw new BusinessException("商品不存在");
        }
        if (!"PUBLISHED".equals(item.getStatus())) {
            throw new BusinessException("商品不可交易");
        }
        if (item.getUserId().equals(buyerId)) {
            throw new BusinessException("不能购买自己的商品");
        }

        QueryWrapper<SecondHandTransaction> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("item_id", request.getItemId());
        queryWrapper.eq("buyer_id", buyerId);
        queryWrapper.notIn("status", "CANCELLED", "COMPLETED");
        Long count = transactionMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BusinessException("您已发起过该商品的交易");
        }

        SecondHandTransaction transaction = new SecondHandTransaction();
        transaction.setItemId(request.getItemId());
        transaction.setBuyerId(buyerId);
        transaction.setSellerId(item.getUserId());
        transaction.setPrice(request.getPrice() != null ? request.getPrice() : item.getPrice());
        transaction.setStatus("PENDING");
        transaction.setBuyerConfirmed(false);
        transaction.setSellerConfirmed(false);
        transaction.setCreatedAt(LocalDateTime.now());

        transactionMapper.insert(transaction);

        logger.info("交易创建成功，交易ID：{}", transaction.getId());
    }

    @Override
    public SecondHandTransaction getTransactionById(Long transactionId) {
        return transactionMapper.selectById(transactionId);
    }

    @Override
    @Transactional
    @CacheEvict(value = "items", allEntries = true)
    public void confirmTransaction(Long userId, Long transactionId) {
        logger.info("确认交易，用户ID：{}，交易ID：{}", userId, transactionId);

        SecondHandTransaction transaction = transactionMapper.selectById(transactionId);
        if (transaction == null) {
            throw new BusinessException("交易不存在");
        }

        boolean isBuyer = transaction.getBuyerId().equals(userId);
        boolean isSeller = transaction.getSellerId().equals(userId);

        if (!isBuyer && !isSeller) {
            throw new BusinessException("无权限操作此交易");
        }

        if ("PENDING".equals(transaction.getStatus())) {
            if (isBuyer) {
                transaction.setBuyerConfirmed(true);
            }
            if (isSeller) {
                transaction.setSellerConfirmed(true);
            }

            if (transaction.getBuyerConfirmed() && transaction.getSellerConfirmed()) {
                transaction.setStatus("CONFIRMED");
                transaction.setConfirmedAt(LocalDateTime.now());

                SecondHandItem item = itemMapper.selectById(transaction.getItemId());
                item.setStatus("SOLD");
                item.setSoldAt(LocalDateTime.now());
                itemMapper.updateById(item);
            }

            transaction.setUpdatedAt(LocalDateTime.now());
            transactionMapper.updateById(transaction);
        }

        logger.info("交易确认成功，交易ID：{}", transactionId);
    }

    @Override
    @Transactional
    public void cancelTransaction(Long userId, Long transactionId) {
        logger.info("取消交易，用户ID：{}，交易ID：{}", userId, transactionId);

        SecondHandTransaction transaction = transactionMapper.selectById(transactionId);
        if (transaction == null) {
            throw new BusinessException("交易不存在");
        }

        boolean isBuyer = transaction.getBuyerId().equals(userId);
        boolean isSeller = transaction.getSellerId().equals(userId);

        if (!isBuyer && !isSeller) {
            throw new BusinessException("无权限操作此交易");
        }

        if (!"PENDING".equals(transaction.getStatus())) {
            throw new BusinessException("该状态不允许取消");
        }

        transaction.setStatus("CANCELLED");
        transaction.setUpdatedAt(LocalDateTime.now());
        transactionMapper.updateById(transaction);

        logger.info("交易取消成功，交易ID：{}", transactionId);
    }

    @Override
    @Transactional
    public void rateTransaction(Long userId, Long transactionId, TransactionRateRequest request, boolean isBuyer) {
        logger.info("评价交易，用户ID：{}，交易ID：{}，买家评价：{}", userId, transactionId, isBuyer);

        SecondHandTransaction transaction = transactionMapper.selectById(transactionId);
        if (transaction == null) {
            throw new BusinessException("交易不存在");
        }

        if (isBuyer) {
            if (!transaction.getBuyerId().equals(userId)) {
                throw new BusinessException("无权限");
            }
            if (!"COMPLETED".equals(transaction.getStatus()) && !"CONFIRMED".equals(transaction.getStatus())) {
                throw new BusinessException("交易未完成，无法评价");
            }
            transaction.setBuyerRating(request.getRating());
            transaction.setBuyerComment(request.getComment());
        } else {
            if (!transaction.getSellerId().equals(userId)) {
                throw new BusinessException("无权限");
            }
            if (!"COMPLETED".equals(transaction.getStatus()) && !"CONFIRMED".equals(transaction.getStatus())) {
                throw new BusinessException("交易未完成，无法评价");
            }
            transaction.setSellerRating(request.getRating());
            transaction.setSellerComment(request.getComment());
        }

        if (transaction.getBuyerRating() != null && transaction.getSellerRating() != null) {
            transaction.setStatus("COMPLETED");
            transaction.setCompletedAt(LocalDateTime.now());
        }

        transaction.setUpdatedAt(LocalDateTime.now());
        transactionMapper.updateById(transaction);

        logger.info("交易评价成功，交易ID：{}", transactionId);
    }

    @Override
    public Page<SecondHandTransaction> getBuyerTransactions(Long buyerId, Integer page, Integer size) {
        Page<SecondHandTransaction> pageParam = new Page<>(page, size);
        QueryWrapper<SecondHandTransaction> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("buyer_id", buyerId);
        queryWrapper.orderByDesc("created_at");
        return transactionMapper.selectPage(pageParam, queryWrapper);
    }

    @Override
    public Page<SecondHandTransaction> getSellerTransactions(Long sellerId, Integer page, Integer size) {
        Page<SecondHandTransaction> pageParam = new Page<>(page, size);
        QueryWrapper<SecondHandTransaction> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("seller_id", sellerId);
        queryWrapper.orderByDesc("created_at");
        return transactionMapper.selectPage(pageParam, queryWrapper);
    }

    @Override
    @Transactional
    @CacheEvict(value = "items", allEntries = true)
    public void addFavorite(Long userId, Long itemId) {
        logger.info("添加收藏，用户ID：{}，商品ID：{}", userId, itemId);

        QueryWrapper<SecondHandFavorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("item_id", itemId);
        Long count = favoriteMapper.selectCount(queryWrapper);

        if (count > 0) {
            return;
        }

        SecondHandFavorite favorite = new SecondHandFavorite();
        favorite.setUserId(userId);
        favorite.setItemId(itemId);
        favorite.setCreatedAt(LocalDateTime.now());
        favoriteMapper.insert(favorite);

        SecondHandItem item = itemMapper.selectById(itemId);
        item.setFavoriteCount(item.getFavoriteCount() + 1);
        itemMapper.updateById(item);

        logger.info("收藏添加成功");
    }

    @Override
    @Transactional
    @CacheEvict(value = "items", allEntries = true)
    public void removeFavorite(Long userId, Long itemId) {
        logger.info("取消收藏，用户ID：{}，商品ID：{}", userId, itemId);

        QueryWrapper<SecondHandFavorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("item_id", itemId);
        favoriteMapper.delete(queryWrapper);

        SecondHandItem item = itemMapper.selectById(itemId);
        if (item != null && item.getFavoriteCount() > 0) {
            item.setFavoriteCount(item.getFavoriteCount() - 1);
            itemMapper.updateById(item);
        }

        logger.info("收藏取消成功");
    }

    @Override
    public List<Long> getUserFavorites(Long userId) {
        QueryWrapper<SecondHandFavorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("created_at");
        List<SecondHandFavorite> favorites = favoriteMapper.selectList(queryWrapper);
        return favorites.stream().map(SecondHandFavorite::getItemId).collect(Collectors.toList());
    }

    @Override
    public boolean isFavorited(Long userId, Long itemId) {
        QueryWrapper<SecondHandFavorite> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("item_id", itemId);
        return favoriteMapper.selectCount(queryWrapper) > 0;
    }

    @Override
    public Page<SecondHandItem> getFavoriteItems(Long userId, Integer page, Integer size) {
        QueryWrapper<SecondHandFavorite> favoriteWrapper = new QueryWrapper<>();
        favoriteWrapper.eq("user_id", userId);
        favoriteWrapper.orderByDesc("created_at");
        List<SecondHandFavorite> favorites = favoriteMapper.selectList(favoriteWrapper);

        List<Long> itemIds = favorites.stream()
                .map(SecondHandFavorite::getItemId)
                .collect(Collectors.toList());

        Page<SecondHandItem> resultPage = new Page<>(page, size);

        if (itemIds.isEmpty()) {
            resultPage.setRecords(new ArrayList<>());
            resultPage.setTotal(0);
            return resultPage;
        }

        QueryWrapper<SecondHandItem> itemWrapper = new QueryWrapper<>();
        itemWrapper.in("id", itemIds);
        List<SecondHandItem> items = itemMapper.selectList(itemWrapper);

        if (items != null && !items.isEmpty()) {
            QueryWrapper<SecondHandImage> imageQuery = new QueryWrapper<>();
            imageQuery.in("item_id", itemIds);
            imageQuery.orderByAsc("sort_order");
            List<SecondHandImage> allImages = imageMapper.selectList(imageQuery);

            Map<Long, List<SecondHandImage>> imageMap = allImages.stream()
                    .collect(Collectors.groupingBy(SecondHandImage::getItemId));

            for (SecondHandItem item : items) {
                List<SecondHandImage> images = imageMap.get(item.getId());
                if (images != null && !images.isEmpty()) {
                    String imageUrls = images.stream()
                            .map(SecondHandImage::getImageUrl)
                            .collect(Collectors.joining(","));
                    item.setImages(imageUrls);
                }
            }
        }

        Map<Long, SecondHandItem> itemMap = items.stream()
                .collect(Collectors.toMap(SecondHandItem::getId, item -> item));

        List<SecondHandItem> sortedItems = itemIds.stream()
                .filter(itemMap::containsKey)
                .map(itemMap::get)
                .collect(Collectors.toList());

        int fromIndex = (page - 1) * size;
        int toIndex = Math.min(fromIndex + size, sortedItems.size());

        List<SecondHandItem> pageItems = sortedItems.subList(fromIndex, toIndex);

        resultPage.setRecords(pageItems);
        resultPage.setTotal(sortedItems.size());

        return resultPage;
    }
}
