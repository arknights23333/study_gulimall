package com.product.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 积分信息
 * 
 * @author LiXuan
 */
@Data
public class Bounds {

    /**
     * 购物积分
     */
    private BigDecimal buyBounds;
    /**
     * 成长积分
     */
    private BigDecimal growBounds;

}
