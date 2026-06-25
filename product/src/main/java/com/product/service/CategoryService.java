package com.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.common.utils.PageUtils;
import com.product.entity.CategoryEntity;
import com.product.vo.Catelog2Vo;

import java.util.List;
import java.util.Map;

/**
 * 商品三级分类
 *
 * @author LiXuan
 * @email niceseason@example.com
 * @date 2026-05-18 17:36:59
 */
public interface CategoryService extends IService<CategoryEntity> {

    PageUtils queryPage(Map<String, Object> params);

    List<CategoryEntity> ListWithTree();

    void removeMenuByIds(List<Long> list);

    Long[] findCategortyPath(Long cateID);

    void updateCascade(CategoryEntity category);

    Map<String, List<Catelog2Vo>> getCatalogJsonFromDbWithRedisLock();

    Map<String, List<Catelog2Vo>> getCatalogJson();

    /**
     * 纯 DB 查询 + @Cacheable 自动缓存
     */
    Map<String, List<Catelog2Vo>> getCatalogJsonData();
}

