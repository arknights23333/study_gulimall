package com.product.vo;

import lombok.Data;

/**
 * 图片信息（SPU 图片 / SKU 图片共用）
 * 
 * @author LiXuan
 */
@Data
public class Images {

    /**
     * 图片地址
     */
    private String imgUrl;
    /**
     * 是否默认图[0-否 1-是]
     */
    private Integer defaultImg;

}
