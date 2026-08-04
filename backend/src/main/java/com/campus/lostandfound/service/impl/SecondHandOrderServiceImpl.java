package com.campus.lostandfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.lostandfound.dto.CreateSecondHandOrderRequest;
import com.campus.lostandfound.entity.SecondHandOrder;
import com.campus.lostandfound.entity.SecondHandItem;
import com.campus.lostandfound.exception.BadRequestException;
import com.campus.lostandfound.exception.NotFoundException;
import com.campus.lostandfound.mapper.SecondHandItemMapper;
import com.campus.lostandfound.mapper.SecondHandOrderMapper;
import com.campus.lostandfound.service.CreditService;
import com.campus.lostandfound.service.SecondHandOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SecondHandOrderServiceImpl implements SecondHandOrderService {

    private static final Logger logger = LoggerFactory.getLogger(SecondHandOrderServiceImpl.class);

    @Autowired
    private SecondHandOrderMapper orderMapper;

    @Autowired
    private SecondHandItemMapper itemMapper;

    @Autowired
    private CreditService creditService;

    @Override
    @Transactional
    public SecondHandOrder createOrder(Long buyerId, CreateSecondHandOrderRequest request) {
        logger.info("用户{} 创建二手订单,商品:{}", buyerId, request.getItemId());

        SecondHandItem item = itemMapper.selectById(request.getItemId());
        if (item == null) {
            throw new NotFoundException("商品不存在");
        }

        if (!"AVAILABLE".equals(item.getStatus())) {
            throw new BadRequestException("商品已下架或已售出");
        }

        if (item.getUserId().equals(buyerId)) {
            throw new BadRequestException("不能购买自己的商品");
        }

        SecondHandOrder order = new SecondHandOrder();
        order.setItemId(item.getId());
        order.setSellerId(item.getUserId());
        order.setBuyerId(buyerId);
        order.setPrice(item.getPrice());
        order.setStatus("PENDING");
        order.setShippingAddress(request.getShippingAddress());
        order.setReceiverName(request.getReceiverName());
        order.setReceiverPhone(request.getReceiverPhone());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        orderMapper.insert(order);

        item.setStatus("RESERVED");
        itemMapper.updateById(item);

        logger.info("二手订单创建成功:{}", order.getId());
        return order;
    }

    @Override
    @Transactional
    public void confirmReceipt(Long orderId, Long userId) {
        logger.info("用户{}确认收货,订单:{}", userId, orderId);

        SecondHandOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new NotFoundException("订单不存在");
        }

        if (!order.getBuyerId().equals(userId)) {
            throw new BadRequestException("只能确认自己的订单");
        }

        if (!"SHIPPED".equals(order.getStatus()) && !"PAID".equals(order.getStatus())) {
            throw new BadRequestException("订单状态不正确");
        }

        order.setStatus("COMPLETED");
        order.setCompletedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);

        SecondHandItem item = itemMapper.selectById(order.getItemId());
        item.setStatus("SOLD");
        itemMapper.updateById(item);

        creditService.addCredit(order.getSellerId(), 30, "二手交易完成");

        logger.info("订单完成确认成功:{}", orderId);
    }

    @Override
    @Transactional
    public void cancelOrder(Long orderId, Long userId) {
        logger.info("用户{}取消订单:{}", userId, orderId);

        SecondHandOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new NotFoundException("订单不存在");
        }

        if (!order.getBuyerId().equals(userId)) {
            throw new BadRequestException("只能取消自己的订单");
        }

        if (!"PENDING".equals(order.getStatus())) {
            throw new BadRequestException("订单状态不正确");
        }

        order.setStatus("CANCELLED");
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);

        SecondHandItem item = itemMapper.selectById(order.getItemId());
        item.setStatus("AVAILABLE");
        itemMapper.updateById(item);

        logger.info("订单取消成功:{}", orderId);
    }

    @Override
    public List<SecondHandOrder> getBuyerOrders(Long userId) {
        return orderMapper.selectByBuyerId(userId);
    }

    @Override
    public List<SecondHandOrder> getSellerOrders(Long userId) {
        return orderMapper.selectBySellerId(userId);
    }

    @Override
    public SecondHandOrder getOrderDetail(Long orderId) {
        return orderMapper.selectById(orderId);
    }
}
