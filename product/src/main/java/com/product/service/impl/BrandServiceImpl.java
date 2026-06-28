package com.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.utils.PageUtils;
import com.common.utils.Query;

import com.product.dao.BrandDao;
import com.product.entity.BrandEntity;
import com.product.service.BrandService;
import com.product.service.CategoryBrandRelationService;
import org.springframework.util.StringUtils;
import org.springframework.transaction.annotation.Transactional;


@Service("brandService")
public class BrandServiceImpl extends ServiceImpl<BrandDao, BrandEntity> implements BrandService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        String key =(String) params.get("key");
        QueryWrapper<BrandEntity> wrapper =new  QueryWrapper<>();

        if(!StringUtils.isEmpty(key)){
            wrapper.eq( "brand_id",key).or().like(  "name",key);
        }

        IPage<BrandEntity> page = this.page(
                new Query<BrandEntity>().getPage(params),
                new QueryWrapper<BrandEntity>()
        );

        return new PageUtils(page);
    }

    @Autowired
    private CategoryBrandRelationService categoryBrandRelationService;

    @Transactional
    public void updateDetail(BrandEntity brand) {
        //保证冗余字段的数据一致
        this.updateById(brand);
        if(!StringUtils.isEmpty(brand.getName())){
            //同步更新其他关联表中的数据
            categoryBrandRelationService.updateBrand(brand.getBrandId(),brand.getName());
            //TODO 更新其他关联
        }
    }

    @Override
    public List<BrandEntity> getBrandsByIds(List<Long> brandIds) {
        List<BrandEntity> list = baseMapper.selectList(new LambdaQueryWrapper<BrandEntity>()
                .in(brandIds != null && !brandIds.isEmpty(), BrandEntity::getBrandId, brandIds));
        return list;
    }

}