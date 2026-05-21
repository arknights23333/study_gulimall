package com.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.common.utils.PageUtils;
import com.order.entity.OrderEntity;

import java.util.Map;

/**
 * 订单
 *
 * @author LiXuan
 * @email niceseason@example.com
 * @date 2026-05-21 19:52:15
 */
public interface OrderService extends IService<OrderEntity> {

    PageUtils queryPage(Map<String, Object> params);
}

