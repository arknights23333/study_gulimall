package com.product.vo;

import lombok.Data;

/**
 * SPU 基本属性
 * 
 * @author LiXuan
 */
@Data
public class BaseAttrs {

    /**
     * 属性id
     */
    private Long attrId;
    /**
     * 属性值（多个值用分号分隔）
     */
    private String attrValues;
    /**
     * 快速展示[0-否 1-是]
     */
    private Integer showDesc;

}
