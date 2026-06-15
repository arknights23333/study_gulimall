package com.product.service.impl;

import com.common.to.MemberPriceTo;
import com.common.to.SkuReductionTo;
import com.common.to.SpuBoundTo;
import com.common.utils.R;
import com.product.entity.*;
import com.product.feign.CouponFeignService;
import com.product.service.*;
import com.product.vo.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.utils.PageUtils;
import com.common.utils.Query;

import com.product.dao.SpuInfoDao;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;


@Slf4j
@Service("spuInfoService")
public class SpuInfoServiceImpl extends ServiceImpl<SpuInfoDao, SpuInfoEntity> implements SpuInfoService {

    @Autowired
    SpuInfoDescService infoDescServic;
    @Autowired
    SpuImagesService imagesService;
    @Autowired
    AttrService attrService;
    @Autowired
    ProductAttrValueService attrValueService;
    @Autowired
    SkuInfoService skuInfoService;
    @Autowired
    SkuImagesService skuImagesService;
    @Autowired
    SkuSaleAttrValueService skuSaleAttrValueService;
    @Autowired
    CouponFeignService couponFeignService;

    @Autowired
    BrandService brandService;

    @Autowired
    CategoryService categoryService;

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<SpuInfoEntity> page = this.page(
                new Query<SpuInfoEntity>().getPage(params),
                new QueryWrapper<SpuInfoEntity>()
        );

        return new PageUtils(page);
    }

    @Override
    public void upSpu(Long spuId) {
        SpuInfoEntity spu = this.getById(spuId);
        if (spu != null) {
            spu.setPublishStatus(1);
            spu.setUpdateTime(new Date());
            this.updateById(spu);
        }
    }


    @Transactional
    @Override
    public void saveSpuInfo(SpuSaveVo vo) {
        //1、保存spu基本信息 pms_spu_info
        SpuInfoEntity infoEntity=new SpuInfoEntity();
        BeanUtils.copyProperties(vo, infoEntity);
        infoEntity.setCreateTime(new Date());
        infoEntity.setUpdateTime(new Date());
        this.saveBaseSpuInfo(infoEntity);

        //2、保存Spu的描述图片 pms_spu_info_desc
        List<String> decript = vo.getDecript();
        if (decript != null && !decript.isEmpty()) {
            SpuInfoDescEntity descEntity = new SpuInfoDescEntity();
            descEntity.setSpuId(infoEntity.getId());
            descEntity.setDecript(String.join(",", decript));
            infoDescServic.saveSpuInfoDesc(descEntity);
        }
        //3、保存spu的图片集 pms_spu_images
        List<String> images = vo.getImages();
        imagesService.saveImages(infoEntity.getId(), images);

        //4、保存spu的规格参数;pms_product_attr_value
        List<BaseAttrs> baseAttrs = vo.getBaseAttrs();
        List<ProductAttrValueEntity> collect = baseAttrs.stream().map(attr -> {
            ProductAttrValueEntity valueEntity = new ProductAttrValueEntity();
            valueEntity.setAttrId(attr.getAttrId());
            AttrEntity id = attrService.getById(attr.getAttrId());
            valueEntity.setAttrName(id.getAttrName());
            valueEntity.setAttrValue(attr.getAttrValues());
            valueEntity.setQuickShow(attr.getShowDesc());
            valueEntity.setSpuId(infoEntity.getId());
            return valueEntity;
        }).collect(Collectors.toList());
        attrValueService.saveProductAttr(collect);

        //5、保存spu的积分信息；gulimall_sms->sms_spu_bounds
        Bounds bounds = vo.getBounds();
        if(bounds != null && bounds.getBuyBounds() != null && bounds.getGrowBounds() != null
                && (bounds.getBuyBounds().compareTo(BigDecimal.ZERO) > 0
                || bounds.getGrowBounds().compareTo(BigDecimal.ZERO) > 0)){
            SpuBoundTo spuBoundTo = new SpuBoundTo();
            BeanUtils.copyProperties(bounds,spuBoundTo);
            spuBoundTo.setSpuId(infoEntity.getId());
            R r = couponFeignService.saveSpuBounds(spuBoundTo);
            if(r.getCode()!=0){
                log.error("远程保存spu积分信息失败");
            }
        }
        //6、保存当前spu对应的所有sku信息；
        //6.1）、sku的基本信息；pms_sku_info
        // 遍历所有 SKU
        List<Skus> skus = vo.getSkus();
        if (skus != null && skus.size() > 0) {
            skus.forEach(item->{
                String defaultImg = "";
                for (Images image : item.getImages()) {
                    if(image.getDefaultImg() == 1){
                        defaultImg = image.getImgUrl();
                    }
                }


                // 1. 创建 SKU 实体，从 VO 拷贝同名属性（skuName、price、skuTitle、skuSubtitle）
                SkuInfoEntity skuInfoEntity = new SkuInfoEntity();
                BeanUtils.copyProperties(item, skuInfoEntity);

                // 2. 补充 VO 中没有但必须的字段
                skuInfoEntity.setBrandId(infoEntity.getBrandId());       // 品牌ID：继承自 SPU
                skuInfoEntity.setCatalogId(infoEntity.getCatalogId());   // 分类ID：继承自 SPU
                skuInfoEntity.setSaleCount(0L);                          // 销量：新商品默认0
                skuInfoEntity.setSpuId(infoEntity.getId());              // 关联 SPU 主键 ⬅️ 光标位置
                skuInfoEntity.setSkuDefaultImg(defaultImg);                        // 默认图片

                skuInfoService.saveSkuInfo(skuInfoEntity);
                //6.2）、sku的图片信息；pms_sku_images
                Long skuId = skuInfoEntity.getSkuId();
                List<SkuImagesEntity> imagesEntities = item.getImages().stream().map(img -> {
                    SkuImagesEntity skuImagesEntity = new SkuImagesEntity();
                    skuImagesEntity.setSkuId(skuId);
                    skuImagesEntity.setImgUrl(img.getImgUrl());
                    skuImagesEntity.setDefaultImg(img.getDefaultImg());
                    return skuImagesEntity;
                }).filter(entity->{
                    return !StringUtils.isEmpty(entity.getImgUrl());
                }).collect(Collectors.toList());
                skuImagesService.saveBatch(imagesEntities);
                //TODU 没有图片路径的无需保存
                //6.3）、sku的销售属性信息：pms_sku_sale_attr_value

                List<Attr> attr = item.getAttr();
                List<SkuSaleAttrValueEntity> collect1 = attr.stream().map(a -> {
                    SkuSaleAttrValueEntity entity = new SkuSaleAttrValueEntity();
                    BeanUtils.copyProperties(a, entity);
                    entity.setSkuId(skuId);
                    return entity;
                }).collect(Collectors.toList());
                skuSaleAttrValueService.saveBatch(collect1);
                //6.4）、sku的优惠、满减等信息；gulimall_sms->sms_sku_ladder\sms_sku_full_reduction\sms_member_price
                SkuReductionTo skuReductionTo = new SkuReductionTo();
                BeanUtils.copyProperties(item,skuReductionTo);
                skuReductionTo.setSkuId(skuId);
                if(item.getMemberPrice() != null){
                    List<MemberPriceTo> memberPriceToList = item.getMemberPrice().stream().map(mp -> {
                        MemberPriceTo memberPriceTo = new MemberPriceTo();
                        BeanUtils.copyProperties(mp, memberPriceTo);
                        return memberPriceTo;
                    }).collect(Collectors.toList());
                    skuReductionTo.setMemberPrice(memberPriceToList);
                }
                if(skuReductionTo.getFullCount() > 0 || skuReductionTo.getFullPrice().compareTo(BigDecimal.ZERO) > 0
                        || skuReductionTo.getMemberPrice() != null){
                    R skuReductionR = couponFeignService.saveSkuReduction(skuReductionTo);
                    if(skuReductionR.getCode()!=0){
                        log.error("远程保存SKU优惠信息失败");
                    }
                }




            });
        }

    }

    public void saveBaseSpuInfo(SpuInfoEntity spuInfo) {
        this.baseMapper.insert(spuInfo);
    }

    @Override
    public PageUtils queryPageByCondition(Map<String, Object> params) {
        QueryWrapper<SpuInfoEntity> wrapper = new QueryWrapper<>();

        // 关键字检索：spuId 精确匹配，或 spuName / spuDescription 模糊匹配
        String key = (String) params.get("key");
        if (!StringUtils.isEmpty(key)) {
            wrapper.and(w -> w.eq("id", key).or().like("spu_name", key).or().like("spu_description", key));
        }

        // 三级分类筛选
        String catelogId = (String) params.get("catelogId");
        if (!StringUtils.isEmpty(catelogId)) {
            wrapper.eq("catalog_id", Long.parseLong(catelogId));
        }

        // 品牌筛选
        String brandId = (String) params.get("brandId");
        if (!StringUtils.isEmpty(brandId)) {
            wrapper.eq("brand_id", Long.parseLong(brandId));
        }

        // 状态筛选
        String status = (String) params.get("status");
        if (!StringUtils.isEmpty(status)) {
            wrapper.eq("publish_status", Integer.parseInt(status));
        }

        IPage<SpuInfoEntity> page = this.page(
                new Query<SpuInfoEntity>().getPage(params),
                wrapper
        );

        // 组装响应 VO，补充品牌名和分类名
        List<SpuInfoEntity> records = page.getRecords();
        List<SpuInfoVo> voList = records.stream().map(entity -> {
            SpuInfoVo vo = new SpuInfoVo();
            BeanUtils.copyProperties(entity, vo);

            // 品牌名
            if (entity.getBrandId() != null) {
                BrandEntity brand = brandService.getById(entity.getBrandId());
                if (brand != null) {
                    vo.setBrandName(brand.getName());
                }
            }

            // 分类名
            if (entity.getCatalogId() != null) {
                CategoryEntity category = categoryService.getById(entity.getCatalogId());
                if (category != null) {
                    vo.setCatalogName(category.getName());
                }
            }

            return vo;
        }).collect(Collectors.toList());

        PageUtils pageUtils = new PageUtils(page);
        pageUtils.setList(voList);
        return pageUtils;
    }


}