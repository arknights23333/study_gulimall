package com.product.service.impl;

import com.product.entity.SkuImagesEntity;
import com.product.entity.SpuInfoDescEntity;
import com.product.service.*;
import com.product.vo.SkuItemVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.utils.PageUtils;
import com.common.utils.Query;
import org.apache.commons.lang.StringUtils;

import com.product.dao.SkuInfoDao;
import com.product.entity.SkuInfoEntity;


@Service("skuInfoService")
public class SkuInfoServiceImpl extends ServiceImpl<SkuInfoDao, SkuInfoEntity> implements SkuInfoService {

    @Autowired
    SkuImagesService skuImagesService;
    @Autowired
    SpuInfoDescService spuInfoDescService;
    @Autowired
    AttrGroupService attrGroupService;
    @Autowired
    SkuSaleAttrValueService skuSaleAttrValueService;
    @Autowired
    ThreadPoolExecutor poolExecutor;
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<SkuInfoEntity> page = this.page(
                new Query<SkuInfoEntity>().getPage(params),
                new QueryWrapper<SkuInfoEntity>()
        );

        return new PageUtils(page);
    }

    @Override
    public PageUtils Bycondition(Map<String, Object> params) {
        QueryWrapper<SkuInfoEntity> wrapper = new QueryWrapper<>();

        // 关键字检索：skuId 精确 或 skuName 模糊
        String key = (String) params.get("key");
        if (!StringUtils.isEmpty(key)) {
            wrapper.and(w -> w.eq("sku_id", key).or().like("sku_name", key));
        }

        // 分类检索
        String catelogId = (String) params.get("catelogId");
        if (!StringUtils.isEmpty(catelogId) && !"0".equals(catelogId)) {
            wrapper.eq("catalog_id", catelogId);
        }

        // 品牌检索
        String brandId = (String) params.get("brandId");
        if (!StringUtils.isEmpty(brandId) && !"0".equals(brandId)) {
            wrapper.eq("brand_id", brandId);
        }

        // 价格区间检索
        String min = (String) params.get("min");
        String max = (String) params.get("max");
        if (!StringUtils.isEmpty(min) && !StringUtils.isEmpty(max) && !("0".equals(min) && "0".equals(max))) {
            try {
                BigDecimal minPrice = new BigDecimal(min);
                BigDecimal maxPrice = new BigDecimal(max);
                // 只有两个都 > 0 且 min <= max 才合理
                if (minPrice.compareTo(BigDecimal.ZERO) > 0 && maxPrice.compareTo(BigDecimal.ZERO) > 0
                        && minPrice.compareTo(maxPrice) <= 0) {
                    wrapper.ge("price", minPrice);
                    wrapper.le("price", maxPrice);
                }
            } catch (NumberFormatException e) {
                // 解析失败，忽略价格条件
            }
        }

        IPage<SkuInfoEntity> page = this.page(
                new Query<SkuInfoEntity>().getPage(params),
                wrapper
        );

        return new PageUtils(page);
    }

    @Override
    public void saveSkuInfo(SkuInfoEntity skuInfoEntity) {
        this.baseMapper.insert(skuInfoEntity);
    }

    @Override
    public List<SkuInfoEntity> getSkusBySpuId(Long spuId) {

        List<SkuInfoEntity> list = this.list(new QueryWrapper<SkuInfoEntity>().eq("spu_id", spuId));
        return list;
    }

    @Override
    public SkuItemVo item(Long skuId) {
        SkuItemVo skuItemVo = new SkuItemVo();

        //1、sku基本信息获取 pms_sku_info
        CompletableFuture<SkuInfoEntity> infoFuture = CompletableFuture
                .supplyAsync(() -> getById(skuId), poolExecutor);

        //2、sku的图片信息 pms_sku_images（与1并行）
        CompletableFuture<List<SkuImagesEntity>> imagesFuture = CompletableFuture
                .supplyAsync(() -> skuImagesService.getImagesBySkuId(skuId), poolExecutor);

        //3、获取spu的销售属性组合（依赖1的结果）
        CompletableFuture<List<SkuItemVo.SkuItemSaleAttrVo>> saleAttrFuture = infoFuture
                .thenApplyAsync((info) -> skuSaleAttrValueService.getSaleAttrById(info.getSpuId()), poolExecutor);

        //4、获取spu的介绍（依赖1的结果）
        CompletableFuture<SpuInfoDescEntity> descFuture = infoFuture
                .thenApplyAsync((info) -> spuInfoDescService.getById(info.getSpuId()), poolExecutor);

        //5、获取spu的规格参数信息（依赖1的结果）
        CompletableFuture<List<SkuItemVo.SpuItemAttrGroupVo>> attrGroupFuture = infoFuture
                .thenApplyAsync((info) -> attrGroupService.getAttrGroupWithAttrsBySpuId(info.getSpuId(), info.getCatalogId()), poolExecutor);

        // 主线程统一等待所有任务完成
        CompletableFuture.allOf(imagesFuture, saleAttrFuture, descFuture, attrGroupFuture).join();

        // 所有任务完成后，主线程统一收集结果
        skuItemVo.setInfo(infoFuture.join());
        skuItemVo.setImages(imagesFuture.join());
        skuItemVo.setSaleAttr(saleAttrFuture.join());
        skuItemVo.setDesp(descFuture.join());
        skuItemVo.setGroupAttrs(attrGroupFuture.join());

        return skuItemVo;
    }

}