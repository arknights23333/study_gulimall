package com.search.vo;

import com.common.to.es.SkuEsModel;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 封装搜索返回结果，返回给前端 Thymeleaf 页面渲染
 */
@Data
public class SearchResult {

    // ========== 商品数据 ==========
    /**
     * ES 查出来的商品列表
     */
    private List<SkuEsModel> products;

    // ========== 分页数据 ==========
    /**
     * 当前页码
     */
    private Integer pageNum;

    /**
     * 总记录数
     */
    private Long total;

    /**
     * 总页数
     */
    private Integer totalPages;

    /**
     * 分页导航条显示的页码列表
     * 如 [1,2,3,4,5]
     */
    private List<Integer> pageNavs;

    // ========== 聚合结果（筛选条件） ==========
    /**
     * 当前结果涉及的所有品牌
     */
    private List<BrandVo> brands;

    /**
     * 当前结果涉及的所有分类
     */
    private List<CatalogVo> catalogs;

    /**
     * 当前结果涉及的所有属性
     */
    private List<AttrVo> attrs;

    /*
     *面包屑导航
     */
    private List<NavVo> navs=new ArrayList<>();

    // ========== 内部 VO ==========
    @Data
    public static class NavVo{
        private String navName;
        private String navValue;
        private String link;
    }
    @Data
    public static class BrandVo {
        private Long brandId;
        private String brandName;
        private String brandImg;
    }

    @Data
    public static class CatalogVo {
        private Long catalogId;
        private String catalogName;
    }

    @Data
    public static class AttrVo {
        private Long attrId;
        private String attrName;
        /**
         * 该属性在当前搜索结果里有哪些可选值
         */
        private List<String> attrValue;
    }
}
