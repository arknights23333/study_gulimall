package com.product.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * SKU 信息
 * 
 * @author LiXuan
 */
@Data
public class Skus {

    /**
     * 销售属性列表（如颜色、内存）
     */
    private List<Attr> attr;
    /**
     * sku 名称
     */
    private String skuName;
    /**
     * 价格
     */
    private BigDecimal price;
    /**
     * 标题
     */
    private String skuTitle;
    /**
     * 副标题
     */
    private String skuSubtitle;
    /**
     * SKU 图片集
     */
    private List<Images> images;
    /**
     * SKU 描述（如 ["黑色", "6GB"]）
     */
    private List<String> descar;
    /**
     * 满几件
     */
    private Integer fullCount;
    /**
     * 折扣
     */
    private BigDecimal discount;
    /**
     * 是否叠加其他优惠[0-不可叠加 1-可叠加]
     */
    private Integer countStatus;
    /**
     * 满多少
     */
    private BigDecimal fullPrice;
    /**
     * 减多少
     */
    private BigDecimal reducePrice;
    /**
     * 满减优惠是否可叠加
     */
    private Integer priceStatus;
    /**
     * 会员价格列表
     */
    private List<MemberPrice> memberPrice;

}
