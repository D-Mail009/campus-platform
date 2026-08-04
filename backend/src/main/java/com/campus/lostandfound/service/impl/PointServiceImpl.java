package com.campus.lostandfound.service.impl;

import com.campus.lostandfound.entity.PointGoods;
import com.campus.lostandfound.entity.PointOrder;
import com.campus.lostandfound.entity.User;
import com.campus.lostandfound.exception.BadRequestException;
import com.campus.lostandfound.exception.NotFoundException;
import com.campus.lostandfound.mapper.PointGoodsMapper;
import com.campus.lostandfound.mapper.PointOrderMapper;
import com.campus.lostandfound.mapper.UserMapper;
import com.campus.lostandfound.service.BadgeService;
import com.campus.lostandfound.service.PointService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PointServiceImpl implements PointService {

    private static final Logger logger = LoggerFactory.getLogger(PointServiceImpl.class);

    @Autowired
    private PointGoodsMapper goodsMapper;

    @Autowired
    private PointOrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private BadgeService badgeService;

    @Override
    public java.util.List<PointGoods> getAvailableGoods() {
        return goodsMapper.selectAvailable();
    }

    @Override
    @Transactional
    public PointOrder exchangeGoods(Long userId, Long goodsId, String address, String contactName, String contactPhone) {
        logger.info("用户 {} 兑换商品 {}", userId, goodsId);

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new NotFoundException("用户不存在");
        }

        PointGoods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            throw new NotFoundException("商品不存在");
        }

        if (!"AVAILABLE".equals(goods.getStatus())) {
            throw new BadRequestException("商品已下架");
        }

        if (goods.getStock() <= 0) {
            throw new BadRequestException("商品库存不足");
        }

        if (user.getCreditScore() < goods.getPoints()) {
            throw new BadRequestException("积分不足，当前积分：" + user.getCreditScore() + "，需要：" + goods.getPoints());
        }

        // 扣除积分
        user.setCreditScore(user.getCreditScore() - goods.getPoints());
        userMapper.updateById(user);

        // 创建订单
        PointOrder order = new PointOrder();
        order.setUserId(userId);
        order.setGoodsId(goodsId);
        order.setPoints(goods.getPoints());
        order.setStatus("PENDING");
        order.setAddress(address);
        order.setContactName(contactName);
        order.setContactPhone(contactPhone);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.insert(order);

        // 减少库存
        goods.setStock(goods.getStock() - 1);
        if (goods.getStock() <= 0) {
            goods.setStatus("SOLD_OUT");
        }
        goods.setUpdatedAt(LocalDateTime.now());
        goodsMapper.updateById(goods);

        logger.info("用户 {} 兑换商品 {} 成功，订单ID：{}", userId, goodsId, order.getId());
        return order;
    }

    @Override
    public java.util.List<PointOrder> getUserOrders(Long userId) {
        return orderMapper.selectByUserId(userId);
    }
}
