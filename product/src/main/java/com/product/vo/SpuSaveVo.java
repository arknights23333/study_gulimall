package com.product.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 新增商品 SPU + SKU 的完整请求 VO
 * 
 * @author LiXuan
 */
@Data
public class SpuSaveVo {

    /**
     * 商品名称
     */
    private String spuName;
    /**
     * 商品描述
     */
    private String spuDescription;
    /**
     * 所属分类id
     */
    private Long catalogId;
    /**
     * 品牌id
     */
    private Long brandId;
    /**
     * 重量
     */
    private BigDecimal weight;
    /**
     * 上架状态[0 - 新建，1 - 上架，2 - 下架]
     */
    private Integer publishStatus;
    /**
     * 商品介绍（多图片地址）
     */
    private List<String> decript;
    /**
     * SPU 图片集
     */
    private List<String> images;
    /**
     * 积分信息
     */
    private Bounds bounds;
    /**
     * 基本属性列表
     */
    private List<BaseAttrs> baseAttrs;
    /**
     * SKU 列表
     */
    private List<Skus> skus;

}
