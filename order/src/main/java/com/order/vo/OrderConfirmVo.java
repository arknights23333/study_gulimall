package com.order.vo;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 订单确认页需要用的数据
 */
@Getter
@Setter
public class OrderConfirmVo {

    // 收货地址，ums_member_receive_address表
    List<MemberAddressVo> address;

    // 所有选中的购物项
    List<OrderItemVo> items;

    // 发票记录 ....

    // 优惠券信息 ...
    Integer integration;

    // 防重令牌
    @Setter @Getter
    String orderToken;

    // SKUID→是否有库存
    Map<Long, Boolean> stocks;

    BigDecimal total;    // 订单总额

    BigDecimal payPrice; // 应付价格

    /**
     * 计算订单总额 = 所有购物项（单价×数量）之和
     */
    public BigDecimal getTotal() {
        BigDecimal sum = new BigDecimal("0");
        if (items != null) {
            for (OrderItemVo item : items) {
                BigDecimal multiply = item.getPrice().multiply(new BigDecimal(item.getCount().toString()));
                sum = sum.add(multiply);
            }
        }
        return sum;
    }

    /**
     * 应付价格（暂无优惠，与总额一致）
     */
    public BigDecimal getPayPrice() {
        return getTotal();
    }

    /**
     * 商品总件数 = 遍历所有购物项的 count 之和
     */
    public Integer getCount() {
        int count = 0;
        if (items != null) {
            for (OrderItemVo item : items) {
                if (item.getCount() != null) {
                    count += item.getCount();
                }
            }
        }
        return count;
    }

}
