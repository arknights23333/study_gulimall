package com.product.vo;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 会员价格
 * 
 * @author LiXuan
 */
@Data
public class MemberPrice {

    /**
     * 会员等级id
     */
    private Long id;
    /**
     * 会员等级名
     */
    private String name;
    /**
     * 会员价
     */
    private BigDecimal price;

}
