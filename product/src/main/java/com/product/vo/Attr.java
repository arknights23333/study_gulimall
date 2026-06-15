package com.product.vo;

import lombok.Data;

/**
 * SKU 销售属性
 * 
 * @author LiXuan
 */
@Data
public class Attr {

    /**
     * 属性id
     */
    private Long attrId;
    /**
     * 属性名
     */
    private String attrName;
    /**
     * 属性值
     */
    private String attrValue;

}
