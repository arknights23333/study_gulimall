package com.search.vo;

import lombok.Data;

import java.util.List;

/**
 * 封装前端搜索页传来的所有查询参数
 *
 * URL 示例:
 * /list.html?keyword=手机&catalog3Id=225&brandId=1&sort=saleCount_desc
 *          &hasStock=1&skuPrice=1_5000&attrs=1_小米:苹果&pageNum=1
 */
@Data
public class SearchParam {

    /**
     * 全文检索关键字
     */
    private String keyword;

    /**
     * 三级分类ID（可选，用户可能从首页分类点进来）
     */
    private Long catalog3Id;

    /**
     * 品牌ID，前端可能传多个，如 brandId=1&brandId=2
     * SpringMVC 自动收集到 List 中
     */
    private List<Long> brandId;

    /**
     * 排序条件
     * saleCount_asc/saleCount_desc  → 按销量
     * skuPrice_asc/skuPrice_desc    → 按价格
     * hotScore_asc/hotScore_desc    → 按热度
     */
    private String sort;

    /**
     * 是否只显示有货: 0/1
     */
    private Integer hasStock;

    /**
     * 价格区间: 1_5000 或 _5000(5000以下) 或 1_(1以上)
     */
    private String skuPrice;

    /**
     * 已选中的属性筛选条件
     * 格式: attrId_attrValue1:attrValue2:attrValue3
     * 前端可传多个: attrs=1_小米:苹果&attrs=2_128G:256G
     */
    private List<String> attrs;

    /**
     * 页码，默认第 1 页
     */
    private Integer pageNum = 1;

    private String _queryString ;

}
