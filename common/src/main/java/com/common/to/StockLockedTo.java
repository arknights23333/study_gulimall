package com.common.to;

import lombok.Data;

/**
 * 库存锁定 TO — 发给 MQ 的消息体
 */
@Data
public class StockLockedTo {

    private Long id;            // 库存工作单的 id
    private StockDetailTo detail; // 库存工作单详情

}
