package com.campus.lostandfound.service;

import com.campus.lostandfound.dto.CreateSecondHandOrderRequest;
import com.campus.lostandfound.entity.SecondHandOrder;

import java.util.List;

/**
 * 二手订单服务
 */
public interface SecondHandOrderService {

    /**
     * 创建订单
     */
    SecondHandOrder createOrder(Long buyerId, CreateSecondHandOrderRequest request);

    /**
     * 确认收货
     */
    void confirmReceipt(Long orderId, Long userId);

    /**
     * 取消订单
     */
    void cancelOrder(Long orderId, Long userId);

    /**
     * 获取买家订单
     */
    List<SecondHandOrder> getBuyerOrders(Long userId);

    /**
     * 获取卖家订单
     */
    List<SecondHandOrder> getSellerOrders(Long userId);

    /**
     * 获取订单详情
     */
    SecondHandOrder getOrderDetail(Long orderId);
}
