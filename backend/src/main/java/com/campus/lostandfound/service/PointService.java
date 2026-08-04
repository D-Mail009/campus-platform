package com.campus.lostandfound.service;

import com.campus.lostandfound.entity.PointGoods;
import com.campus.lostandfound.entity.PointOrder;

import java.util.List;

/**
 * 积分服务接口
 */
public interface PointService {

    /**
     * 获取可用商品列表
     */
    List<PointGoods> getAvailableGoods();

    /**
     * 兑换商品
     */
    PointOrder exchangeGoods(Long userId, Long goodsId, String address, String contactName, String contactPhone);

    /**
     * 获取用户订单列表
     */
    List<PointOrder> getUserOrders(Long userId);
}
