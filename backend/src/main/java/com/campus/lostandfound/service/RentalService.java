package com.campus.lostandfound.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.CreateRentalOrderRequest;
import com.campus.lostandfound.entity.RentalItem;
import com.campus.lostandfound.entity.RentalOrder;

import java.util.List;

/**
 * 租赁服务
 */
public interface RentalService {

    /**
     * 获取可租赁物品列表
     */
    Page<RentalItem> listAvailable(int page, int size);

    /**
     * 获取我的租赁物品
     */
    List<RentalItem> getMyItems(Long userId);

    /**
     * 发布租赁物品
     */
    RentalItem publishItem(Long userId, RentalItem item);

    /**
     * 创建租赁订单
     */
    RentalOrder createOrder(Long renterId, CreateRentalOrderRequest request);

    /**
     * 归还物品
     */
    RentalOrder processReturn(Long orderId, Long userId);

    /**
     * 取消订单
     */
    void cancelOrder(Long orderId, Long userId);

    /**
     * 获取我的租借订单
     */
    List<RentalOrder> getMyRentalOrders(Long userId);

    /**
     * 获取我的出租订单
     */
    List<RentalOrder> getMyOwnerOrders(Long userId);

    /**
     * 获取物品详情
     */
    RentalItem getItemDetail(Long itemId);
}
