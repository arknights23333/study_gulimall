package com.search.service;

import com.search.vo.SearchParam;
import com.search.vo.SearchResult;

/**
 * 商品检索服务
 */
public interface MallSearchService {

    /**
     * 根据参数从 ES 检索商品
     * @param param 检索条件（关键字、分类、品牌、排序、分页等）
     * @return 检索结果（商品列表 + 聚合筛选 + 分页信息）
     */
    SearchResult search(SearchParam param);
}
