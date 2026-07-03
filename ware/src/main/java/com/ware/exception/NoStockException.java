package com.ware.exception;

/**
 * 库存不足异常
 * 
 * @author LiXuan
 * @email niceseason@example.com
 */
public class NoStockException extends RuntimeException {

    private Long skuId;

    public NoStockException(Long skuId) {
        super("商品id:" + skuId + ";没有足够的库存了");
        this.skuId = skuId;
    }

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

}
