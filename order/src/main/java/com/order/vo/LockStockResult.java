package com.order.vo;

import lombok.Data;

/**
 * 锁库存结果
 */
@Data
public class LockStockResult {

    /**
     * skuId
     */
    private Long skuId;

    /**
     * 锁定数量
     */
    private Integer num;

    /**
     * 是否锁定成功
     */
    private boolean locked;

}
