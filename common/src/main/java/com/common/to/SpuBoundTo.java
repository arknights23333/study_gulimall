package com.common.to;

import lombok.Data;

import java.math.BigDecimal;

/**
 * SPU 积分传输对象（Feign 调用 coupon 服务时用）
 * 
 * @author LiXuan
 */
@Data
public class SpuBoundTo {

    private Long spuId;
    private BigDecimal buyBounds;
    private BigDecimal growBounds;
    private Integer work;

}
