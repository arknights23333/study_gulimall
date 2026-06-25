package com.product.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.utils.PageUtils;
import com.common.utils.Query;

import com.product.dao.CategoryDao;
import com.product.entity.CategoryEntity;
import com.product.service.CategoryService;
import com.product.service.CategoryBrandRelationService;
import com.product.vo.Catelog2Vo;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.transaction.annotation.Transactional;


@Service("categoryService")
public class CategoryServiceImpl extends ServiceImpl<CategoryDao, CategoryEntity> implements CategoryService {

    @Autowired
    private CategoryBrandRelationService categoryBrandRelationService;
    @Autowired
    private RedissonClient redissonClient;
    @Autowired
    private CacheManager cacheManager;
    @Autowired
    @Lazy
    private CategoryService self;  // 自注入，调用 @Cacheable 代理方法
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<CategoryEntity> page = this.page(
                new Query<CategoryEntity>().getPage(params),
                new QueryWrapper<CategoryEntity>()
        );

        return new PageUtils(page);
    }
    @CacheEvict(value = "category", allEntries = true)
    @Override
    public void removeMenuByIds(List<Long> list) {
        //TODO检查删除的菜单是否有儿子
    baseMapper.deleteBatchIds(list);
    }

    @Override
    public Long[] findCategortyPath(Long cateID) {
        List<Long> paths = new ArrayList<>();
        List<Long> ParentPath =findParentPath(cateID,paths);

        Collections.reverse(ParentPath);

        return ParentPath.toArray(new Long[ParentPath.size()]);
    }

    private  List<Long> findParentPath(Long catelogId,List<Long> Path)
    {
        Path.add(catelogId);
        CategoryEntity c=this.getById(catelogId);

        if(c.getParentCid()!=0)
            {
                findParentPath(c.getParentCid(),Path);
            }
        return Path;
    }
    @Override
    public List<CategoryEntity> ListWithTree() {

        List<CategoryEntity> categoryEntities= baseMapper.selectList(null);

//2.1、找到所有的一级分类
        List<CategoryEntity> level1Menus =  categoryEntities.stream().filter(categoryEntity ->
                categoryEntity.getParentCid() == 0
        ).map((menu)->{
            menu.setChildren(getChildrens(menu, categoryEntities));
            return menu;
        }).sorted((menu1,menu2)->{
            return (menu1.getSort()==null?0:menu1.getSort()) - (menu2.getSort()==null?0:menu2.getSort());
        }).collect(Collectors.toList());


        return level1Menus;
    }



    //递归查找所有菜单的子菜单
    private List<CategoryEntity> getChildrens(CategoryEntity root, List<CategoryEntity> all) {

        List<CategoryEntity> children = all.stream().filter(categoryEntity -> {
            return categoryEntity.getParentCid() == root.getCatId();
        }).map(categoryEntity -> {
            categoryEntity.setChildren(getChildrens(categoryEntity, all));
            return categoryEntity;
        }).sorted((menu1, menu2) -> {
            return (menu1.getSort()==null?0:menu1.getSort()) - (menu2.getSort()==null?0:menu2.getSort());
        }).collect(Collectors.toList());

        return children;
    }
    @CacheEvict(value = "category", allEntries = true)
    @Transactional
    @Override
    public void updateCascade(CategoryEntity category) {
        this.updateById(category);
        categoryBrandRelationService.updateCategory(category.getCatId(), category.getName());
    }

    // ==================== 对外：缓存快查 → 未命中走分布式锁 ====================
    @Override
    public Map<String, List<Catelog2Vo>> getCatalogJson() {
        // 1. 先用 Spring CacheManger 快查（与 @Cacheable 共用同一 key）
        Cache categoryCache = cacheManager.getCache("category");
        if (categoryCache != null) {
            Cache.ValueWrapper wrapper = categoryCache.get("catalogJSON");
            if (wrapper != null) {
                return (Map<String, List<Catelog2Vo>>) wrapper.get();
            }
        }
        // 2. 缓存未命中 → 走分布式锁，防止击穿
        return getCatalogJsonFromDbWithRedisLock();
    }

    // ==================== 分布式锁：拿锁后调 @Cacheable 方法 ====================
    @Override
    public Map<String, List<Catelog2Vo>> getCatalogJsonFromDbWithRedisLock() {
        RLock lock = redissonClient.getLock("catalogJSON-lock");
        lock.lock();
        try {
            // 通过代理 self 调用，让 @Cacheable 生效
            // 锁内第一个线程 → DB 查询 + 写缓存；后续线程 → 直接命中缓存
            return self.getCatalogJsonData();
        } finally {
            lock.unlock();
        }
    }

    // ==================== 纯 DB 查询，@Cacheable 自动缓存 ====================
    @Override
    @Cacheable(value = "category", key = "'catalogJSON'")
    public Map<String, List<Catelog2Vo>> getCatalogJsonData() {
        // 1. 一次查出所有分类
        List<CategoryEntity> allCategories = baseMapper.selectList(null);

        // 2. 找出所有一级分类
        List<CategoryEntity> level1Categories = allCategories.stream()
                .filter(c -> c.getParentCid() == 0)
                .collect(Collectors.toList());

        // 3. 把二级、三级按父ID分组，方便快速查找
        Map<Long, List<CategoryEntity>> childrenMap = allCategories.stream()
                .filter(c -> c.getParentCid() != 0)
                .collect(Collectors.groupingBy(CategoryEntity::getParentCid));

        // 4. 组装结果 Map<一级分类ID, List<二级分类VO>>
        Map<String, List<Catelog2Vo>> result = new HashMap<>();
        level1Categories.forEach(level1 -> {
            List<Catelog2Vo> catelog2List = new ArrayList<>();

            List<CategoryEntity> level2List = childrenMap.getOrDefault(level1.getCatId(), Collections.emptyList());
            level2List.forEach(level2 -> {
                Catelog2Vo catelog2Vo = new Catelog2Vo();
                catelog2Vo.setCatalog1Id(level1.getCatId().toString());
                catelog2Vo.setId(level2.getCatId().toString());
                catelog2Vo.setName(level2.getName());

                List<CategoryEntity> level3List = childrenMap.getOrDefault(level2.getCatId(), Collections.emptyList());
                List<Catelog2Vo.Catalog3Vo> catalog3List = level3List.stream().map(level3 -> {
                    Catelog2Vo.Catalog3Vo catalog3Vo = new Catelog2Vo.Catalog3Vo();
                    catalog3Vo.setCatalog2Id(level2.getCatId().toString());
                    catalog3Vo.setId(level3.getCatId().toString());
                    catalog3Vo.setName(level3.getName());
                    return catalog3Vo;
                }).collect(Collectors.toList());

                catelog2Vo.setCatalog3List(catalog3List);
                catelog2List.add(catelog2Vo);
            });

            result.put(level1.getCatId().toString(), catelog2List);
        });

        // @Cacheable 自动将返回值存入 Redis，无需手动 set
        return result;
    }
}