package com.product.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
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

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;

import org.apache.commons.lang.StringUtils;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.transaction.annotation.Transactional;


@Service("categoryService")
public class CategoryServiceImpl extends ServiceImpl<CategoryDao, CategoryEntity> implements CategoryService {

    @Autowired
    private CategoryBrandRelationService categoryBrandRelationService;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    @Autowired
    private RedissonClient redissonClient;
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<CategoryEntity> page = this.page(
                new Query<CategoryEntity>().getPage(params),
                new QueryWrapper<CategoryEntity>()
        );

        return new PageUtils(page);
    }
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
    @Transactional
    @Override
    public void updateCascade(CategoryEntity category) {
        this.updateById(category);
        categoryBrandRelationService.updateCategory(category.getCatId(), category.getName());
    }

    // ==================== 查数据库 + 写缓存（加本地锁） ====================
    @Override
    public Map<String, List<Catelog2Vo>> getCatalogJsonFromDb() {
        // 本地锁：只让一个线程去查数据库，防止缓存击穿
        synchronized (this) {
            // 双检：拿到锁后再查一次缓存，可能上一个线程已经写入了
            return getDataFromDb();
        }
    }

    private Map<String, List<Catelog2Vo>> getDataFromDb() {
        String catalogJSON = stringRedisTemplate.opsForValue().get("catalogJSON");
        if (!StringUtils.isEmpty(catalogJSON)) {
            return JSON.parseObject(catalogJSON,
                    new TypeReference<Map<String, List<Catelog2Vo>>>() {
                    });
        }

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

        // 5. 查完数据库后，把结果写入缓存
        stringRedisTemplate.opsForValue().set("catalogJSON", JSON.toJSONString(result));
        return result;
    }

    // ==================== 分布式锁版本（Redisson，不用写没 lock 住的逻辑）====================
    @Override
    public Map<String, List<Catelog2Vo>> getCatalogJsonFromDbWithRedisLock() {
        // 1. 拿到锁（拿不到就阻塞等待，不用自己写 else 重试）
        RLock lock = redissonClient.getLock("catalogJSON-lock");
        lock.lock();
        try {
            return getDataFromDb();
        } finally {
            // 2. 解锁（Redisson 内部用 Lua 保证原子性 + UUID 防误删）
            lock.unlock();
        }
    }

    // ==================== 带缓存的对外方法 ====================
    @Override
    public Map<String, List<Catelog2Vo>> getCatalogJson() {
        // 先查缓存
        String catalogJSON = stringRedisTemplate.opsForValue().get("catalogJSON");

        if (!StringUtils.isEmpty(catalogJSON)) {
            // 缓存命中 → 直接返回
            return JSON.parseObject(catalogJSON,
                    new TypeReference<Map<String, List<Catelog2Vo>>>() {});
        }

        // 缓存未命中 → 调加锁方法（内部会读缓存双检 + 查DB + 写缓存）
        return getCatalogJsonFromDb();
    }
}