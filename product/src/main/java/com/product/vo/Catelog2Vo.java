package com.product.vo;

import lombok.Data;
import java.util.List;

/**
 * 二级分类 VO — 首页三级分类数据
 */
@Data
public class Catelog2Vo {

    private String catalog1Id;      // 一级分类 ID
    private String id;               // 二级分类 ID
    private String name;             // 二级分类名
    private List<Catalog3Vo> catalog3List;  // 该二级分类下的三级分类列表

    /**
     * 三级分类 VO
     */
    @Data
    public static class Catalog3Vo {
        private String catalog2Id;   // 二级分类 ID（父）
        private String id;            // 三级分类 ID
        private String name;          // 三级分类名
    }
}
