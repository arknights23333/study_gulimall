package com.cart.vo;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class SkuInfoVo {

    private Long skuId;
    private Long spuId;
    private String skuName;
    private String skuTitle;
    private String skuSubtitle;
    private BigDecimal price;
    private String skuDefaultImg;
    private BigDecimal weight;
}
