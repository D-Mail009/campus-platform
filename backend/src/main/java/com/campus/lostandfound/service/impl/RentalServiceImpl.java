package com.campus.lostandfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.lostandfound.dto.CreateRentalOrderRequest;
import com.campus.lostandfound.entity.RentalItem;
import com.campus.lostandfound.entity.RentalOrder;
import com.campus.lostandfound.exception.BadRequestException;
import com.campus.lostandfound.exception.NotFoundException;
import com.campus.lostandfound.mapper.RentalItemMapper;
import com.campus.lostandfound.mapper.RentalOrderMapper;
import com.campus.lostandfound.service.CreditService;
import com.campus.lostandfound.service.RentalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class RentalServiceImpl implements RentalService {

    private static final Logger logger = LoggerFactory.getLogger(RentalServiceImpl.class);

    @Autowired
    private RentalItemMapper itemMapper;

    @Autowired
    private RentalOrderMapper orderMapper;

    @Autowired
    private CreditService creditService;

    @Override
    public Page<RentalItem> listAvailable(int page, int size) {
        Page<RentalItem> pageRequest = new Page<>(page, size);
        LambdaQueryWrapper<RentalItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RentalItem::getStatus, "AVAILABLE");
        wrapper.orderByDesc(RentalItem::getCreatedAt);
        return itemMapper.selectPage(pageRequest, wrapper);
    }

    @Override
    public List<RentalItem> getMyItems(Long userId) {
        return itemMapper.selectByUserId(userId);
    }

    @Override
    @Transactional
    public RentalItem publishItem(Long userId, RentalItem item) {
        logger.info("用户{}发布租赁物品:{}", userId, item.getTitle());

        item.setUserId(userId);
        item.setStatus("AVAILABLE");
        item.setCreatedAt(LocalDateTime.now());
        item.setUpdatedAt(LocalDateTime.now());
        itemMapper.insert(item);

        return item;
    }

    @Override
    @Transactional
    public RentalOrder createOrder(Long renterId, CreateRentalOrderRequest request) {
        logger.info("用户{}创建租赁订单:{}", renterId, request.getItemId());

        RentalItem item = itemMapper.selectById(request.getItemId());
        if (item == null) {
            throw new NotFoundException("租赁物品不存在");
        }

        if (!"AVAILABLE".equals(item.getStatus())) {
            throw new BadRequestException("物品已租出或不可用");
        }

        if (item.getUserId().equals(renterId)) {
            throw new BadRequestException("不能租赁自己的物品");
        }

        if (request.getStartDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("开始日期不能早于今天");
        }

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("结束日期不能早于开始日期");
        }

        long totalDays = ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;
        BigDecimal totalRent = item.getDailyPrice().multiply(new BigDecimal(totalDays));

        RentalOrder order = new RentalOrder();
        order.setItemId(item.getId());
        order.setOwnerId(item.getUserId());
        order.setRenterId(renterId);
        order.setStartDate(request.getStartDate());
        order.setEndDate(request.getEndDate());
        order.setTotalDays((int) totalDays);
        order.setTotalRent(totalRent);
        order.setDeposit(item.getDeposit());
        order.setStatus("PENDING");
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        orderMapper.insert(order);

        item.setStatus("RENTED");
        itemMapper.updateById(item);

        logger.info("租赁订单创建成功:{}", order.getId());
        return order;
    }

    @Override
    @Transactional
    public RentalOrder processReturn(Long orderId, Long userId) {
        logger.info("处理归还订单:{}", orderId);

        RentalOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new NotFoundException("订单不存在");
        }

        if (!order.getRenterId().equals(userId) && !order.getOwnerId().equals(userId)) {
            throw new BadRequestException("无权操作此订单");
        }

        if (!"ACTIVE".equals(order.getStatus()) && !"PAID".equals(order.getStatus())) {
            throw new BadRequestException("订单状态不正确");
        }

        order.setStatus("RETURNED");
        order.setReturnedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);

        RentalItem item = itemMapper.selectById(order.getItemId());
        item.setStatus("AVAILABLE");
        itemMapper.updateById(item);

        order.setStatus("COMPLETED");
        orderMapper.updateById(order);

        creditService.addCredit(order.getOwnerId(), 20, "租赁交易完成");

        logger.info("租赁归还完成:{}", orderId);
        return order;
    }

    @Override
    @Transactional
    public void cancelOrder(Long orderId, Long userId) {
        logger.info("用户{}取消租赁订单:{}", userId, orderId);

        RentalOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new NotFoundException("订单不存在");
        }

        if (!order.getRenterId().equals(userId)) {
            throw new BadRequestException("只能取消自己的订单");
        }

        if (!"PENDING".equals(order.getStatus())) {
            throw new BadRequestException("订单状态不正确");
        }

        order.setStatus("CANCELLED");
        order.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(order);

        RentalItem item = itemMapper.selectById(order.getItemId());
        item.setStatus("AVAILABLE");
        itemMapper.updateById(item);

        logger.info("租赁订单取消成功:{}", orderId);
    }

    @Override
    public List<RentalOrder> getMyRentalOrders(Long userId) {
        return orderMapper.selectByRenterId(userId);
    }

    @Override
    public List<RentalOrder> getMyOwnerOrders(Long userId) {
        return orderMapper.selectByOwnerId(userId);
    }

    @Override
    public RentalItem getItemDetail(Long itemId) {
        return itemMapper.selectById(itemId);
    }
}
