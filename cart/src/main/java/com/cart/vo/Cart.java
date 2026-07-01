package com.cart.vo;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Cart {

    private List<CartItem> items;

    private Integer countNum;
    private Integer countType;
    private BigDecimal totalAmount;
    private BigDecimal reduce=new BigDecimal(0);

    public List<CartItem> getItems() {
        return items;
    }

    public void setItems(List<CartItem> items) {
        this.items = items;
    }

    /**
     * 商品总数量 = 所有购物项数量之和
     */
    public Integer getCountNum() {
        if (items == null || items.isEmpty()) {
            return 0;
        }
        int sum = 0;
        for (CartItem item : items) {
            if (item.getCount() != null) {
                sum += item.getCount();
            }
        }
        return sum;
    }

    public void setCountNum(Integer countNum) {
        this.countNum = countNum;
    }

    /**
     * 商品类型数量 = 购物项个数
     */
    public Integer getCountType() {
        if (items == null || items.isEmpty()) {
            return 0;
        }
        return items.size();
    }

    public void setCountType(Integer countType) {
        this.countType = countType;
    }

    /**
     * 商品总价 = 所有选中购物项总价之和
     */
    public BigDecimal getTotalAmount() {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            if (item.getCheck()) {
                total = total.add(item.getTotalPrice());
            }
        }
        return total;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    /**
     * 减免价格（由优惠券等外部逻辑设置）
     */
    public BigDecimal getReduce() {
        return reduce == null ? BigDecimal.ZERO : reduce;
    }

    public void setReduce(BigDecimal reduce) {
        this.reduce = reduce;
    }

}
