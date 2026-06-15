package com.common.to;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 会员价格传输对象
 *
 * @author LiXuan
 */
@Data
public class MemberPriceTo {

    private Long id;
    private String name;
    private BigDecimal price;

}
