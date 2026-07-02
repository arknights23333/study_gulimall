package com.order.vo;

import lombok.Data;

/**
 * SKU 库存 VO
 */
@Data
public class SkuStockVo {

    private Long skuId;
    private Boolean hasStock;

}
