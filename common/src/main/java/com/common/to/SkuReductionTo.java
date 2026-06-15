package com.common.to;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * SKU 满减、阶梯价、会员价传输对象（Feign 调用 coupon 服务时用）
 * 
 * @author LiXuan
 */
@Data
public class SkuReductionTo {

    private Long skuId;
    private Integer fullCount;
    private BigDecimal discount;
    private Integer countStatus;
    private BigDecimal fullPrice;
    private BigDecimal reducePrice;
    private Integer priceStatus;
    private List<MemberPriceTo> memberPrice;

}
