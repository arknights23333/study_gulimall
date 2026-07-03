package com.product.service.impl;

import com.alibaba.fastjson.TypeReference;
import com.common.to.MemberPriceTo;
import com.common.to.SkuHasStockVo;
import com.common.to.SkuReductionTo;
import com.common.to.SpuBoundTo;
import com.common.to.es.SkuEsModel;
import com.common.utils.R;
import com.product.entity.*;
import com.product.feign.CouponFeignService;
import com.product.feign.SearchFeignService;
import com.product.feign.WareFeignService;
import com.product.service.*;
import com.product.vo.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.utils.PageUtils;
import com.common.utils.Query;

import com.product.dao.SpuInfoDao;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.product.ProductConstant;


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
    @Autowired
    private WareFeignService wareFeignService;

    @Autowired
    SearchFeignService searchFeignService;
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<SpuInfoEntity> page = this.page(
                new Query<SpuInfoEntity>().getPage(params),
                new QueryWrapper<SpuInfoEntity>()
        );

        return new PageUtils(page);
    }

    @Override
    public SpuInfoEntity getSpuInfoBySkuId(Long skuId) {
        SkuInfoEntity sku = skuInfoService.getById(skuId);
        if (sku == null) {
            return null;
        }
        return this.getById(sku.getSpuId());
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
        //1銆佷繚瀛榮pu鍩烘湰淇℃伅 pms_spu_info
        SpuInfoEntity infoEntity=new SpuInfoEntity();
        BeanUtils.copyProperties(vo, infoEntity);
        infoEntity.setCreateTime(new Date());
        infoEntity.setUpdateTime(new Date());
        this.saveBaseSpuInfo(infoEntity);

        //2銆佷繚瀛楽pu鐨勬弿杩板浘鐗?pms_spu_info_desc
        List<String> decript = vo.getDecript();
        if (decript != null && !decript.isEmpty()) {
            SpuInfoDescEntity descEntity = new SpuInfoDescEntity();
            descEntity.setSpuId(infoEntity.getId());
            descEntity.setDecript(String.join(",", decript));
            infoDescServic.saveSpuInfoDesc(descEntity);
        }
        //3銆佷繚瀛榮pu鐨勫浘鐗囬泦 pms_spu_images
        List<String> images = vo.getImages();
        imagesService.saveImages(infoEntity.getId(), images);

        //4銆佷繚瀛榮pu鐨勮鏍煎弬鏁?pms_product_attr_value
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

        //5銆佷繚瀛榮pu鐨勭Н鍒嗕俊鎭紱gulimall_sms->sms_spu_bounds
        Bounds bounds = vo.getBounds();
        if(bounds != null && bounds.getBuyBounds() != null && bounds.getGrowBounds() != null
                && (bounds.getBuyBounds().compareTo(BigDecimal.ZERO) > 0
                || bounds.getGrowBounds().compareTo(BigDecimal.ZERO) > 0)){
            SpuBoundTo spuBoundTo = new SpuBoundTo();
            BeanUtils.copyProperties(bounds,spuBoundTo);
            spuBoundTo.setSpuId(infoEntity.getId());
            R r = couponFeignService.saveSpuBounds(spuBoundTo);
            if(r.getCode()!=0){
                SpuInfoServiceImpl.log.error("杩滅▼淇濆瓨spu绉垎淇℃伅澶辫触");
            }
        }
        //6銆佷繚瀛樺綋鍓峴pu瀵瑰簲鐨勬墍鏈塻ku淇℃伅锛?
        //6.1锛夈€乻ku鐨勫熀鏈俊鎭紱pms_sku_info
        // 閬嶅巻鎵€鏈?SKU
        List<Skus> skus = vo.getSkus();
        if (skus != null && skus.size() > 0) {
            skus.forEach(item->{
                String defaultImg = "";
                for (Images image : item.getImages()) {
                    if(image.getDefaultImg() == 1){
                        defaultImg = image.getImgUrl();
                    }
                }


                // 1. 鍒涘缓 SKU 瀹炰綋锛屼粠 VO 鎷疯礉鍚屽悕灞炴€э紙skuName銆乸rice銆乻kuTitle銆乻kuSubtitle锛?
                SkuInfoEntity skuInfoEntity = new SkuInfoEntity();
                BeanUtils.copyProperties(item, skuInfoEntity);

                // 2. 琛ュ厖 VO 涓病鏈変絾蹇呴』鐨勫瓧娈?
                skuInfoEntity.setBrandId(infoEntity.getBrandId());       // 鍝佺墝ID锛氱户鎵胯嚜 SPU
                skuInfoEntity.setCatalogId(infoEntity.getCatalogId());   // 鍒嗙被ID锛氱户鎵胯嚜 SPU
                skuInfoEntity.setSaleCount(0L);                          // 閿€閲忥細鏂板晢鍝侀粯璁?
                skuInfoEntity.setSpuId(infoEntity.getId());              // 鍏宠仈 SPU 涓婚敭 猬咃笍 鍏夋爣浣嶇疆
                skuInfoEntity.setSkuDefaultImg(defaultImg);                        // 榛樿鍥剧墖

                skuInfoService.saveSkuInfo(skuInfoEntity);
                //6.2锛夈€乻ku鐨勫浘鐗囦俊鎭紱pms_sku_images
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
                //TODU 娌℃湁鍥剧墖璺緞鐨勬棤闇€淇濆瓨
                //6.3锛夈€乻ku鐨勯攢鍞睘鎬т俊鎭細pms_sku_sale_attr_value

                List<Attr> attr = item.getAttr();
                List<SkuSaleAttrValueEntity> collect1 = attr.stream().map(a -> {
                    SkuSaleAttrValueEntity entity = new SkuSaleAttrValueEntity();
                    BeanUtils.copyProperties(a, entity);
                    entity.setSkuId(skuId);
                    return entity;
                }).collect(Collectors.toList());
                skuSaleAttrValueService.saveBatch(collect1);
                //6.4锛夈€乻ku鐨勪紭鎯犮€佹弧鍑忕瓑淇℃伅锛沢ulimall_sms->sms_sku_ladder\sms_sku_full_reduction\sms_member_price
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
                        SpuInfoServiceImpl.log.error("杩滅▼淇濆瓨SKU浼樻儬淇℃伅澶辫触");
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

        // 鍏抽敭瀛楁绱細spuId 绮剧‘鍖归厤锛屾垨 spuName / spuDescription 妯＄硦鍖归厤
        String key = (String) params.get("key");
        if (!StringUtils.isEmpty(key)) {
            wrapper.and(w -> w.eq("id", key).or().like("spu_name", key).or().like("spu_description", key));
        }

        // 涓夌骇鍒嗙被绛涢€?
        String catelogId = (String) params.get("catelogId");
        if (!StringUtils.isEmpty(catelogId)) {
            wrapper.eq("catalog_id", Long.parseLong(catelogId));
        }

        // 鍝佺墝绛涢€?
        String brandId = (String) params.get("brandId");
        if (!StringUtils.isEmpty(brandId)) {
            wrapper.eq("brand_id", Long.parseLong(brandId));
        }

        // 鐘舵€佺瓫閫?
        String status = (String) params.get("status");
        if (!StringUtils.isEmpty(status)) {
            wrapper.eq("publish_status", Integer.parseInt(status));
        }

        IPage<SpuInfoEntity> page = this.page(
                new Query<SpuInfoEntity>().getPage(params),
                wrapper
        );

        // 缁勮鍝嶅簲 VO锛岃ˉ鍏呭搧鐗屽悕鍜屽垎绫诲悕
        List<SpuInfoEntity> records = page.getRecords();
        List<SpuInfoVo> voList = records.stream().map(entity -> {
            SpuInfoVo vo = new SpuInfoVo();
            BeanUtils.copyProperties(entity, vo);

            // 鍝佺墝鍚?
            if (entity.getBrandId() != null) {
                BrandEntity brand = brandService.getById(entity.getBrandId());
                if (brand != null) {
                    vo.setBrandName(brand.getName());
                }
            }

            // 鍒嗙被鍚?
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


    @Override
    public void up(Long spuId) {
        //1、查出当前spuid对应的所有sku信息，品牌的名字。
        List<SkuInfoEntity> skus = skuInfoService.getSkusBySpuId(spuId);

        List<Long> skuIdList = skus.stream().map(SkuInfoEntity::getSkuId).collect(Collectors.toList());
        //TODO 4、查询当前sku的所有可以被用来检索的规格属性，
        List<ProductAttrValueEntity> baseAttrs = attrValueService.baseAttrListForSpu(spuId);
        List<Long> attrIds = baseAttrs.stream().map(attr -> {
            return attr.getAttrId();
        }).collect(Collectors.toList());

        List<Long> searchAttrIds = attrService.selectSearchAttrIds(attrIds);
        Set<Long> idSet = new HashSet<>(searchAttrIds);

        List<SkuEsModel.Attrs> attrsList = baseAttrs.stream().filter(item -> {
            return idSet.contains(item.getAttrId());
        }).map(item -> {
            SkuEsModel.Attrs attrs1 = new SkuEsModel.Attrs();
            BeanUtils.copyProperties(item, attrs1);
            return attrs1;
        }).collect(Collectors.toList());
        //TODO 1、发送远程调用，库存系统查询是否有库存
        Map<Long, Boolean> stockMap=null;
        try{
            R skusHasStock = wareFeignService.getSkusHasStock(skuIdList);
            List<SkuHasStockVo> data = skusHasStock.getData(
                new TypeReference<List<SkuHasStockVo>>(){});
            stockMap = data.stream()
                    .collect(Collectors.toMap(SkuHasStockVo::getSkuId, item -> item.getHasStock()));
        }catch(Exception e){
            log.error("库存服务查询远程调用出现异常,信息{}",e);
        }

        //2、封装每个sku的信息
        Map<Long, Boolean> finalStockMap = stockMap;
        List<SkuEsModel> uoProducts = skus.stream().map(sku -> {
            //组装需要的数据
            SkuEsModel esModel = new SkuEsModel();
            BeanUtils.copyProperties(sku,esModel);
            //skuPrice,skuImg,
            esModel.setSkuPrice(sku.getPrice());
            esModel.setSkuImg(sku.getSkuDefaultImg());
            //hasStock,hotScore
            if(finalStockMap == null){
                esModel.setHasStock(true);
            }else {
                esModel.setHasStock(finalStockMap.getOrDefault(sku.getSkuId(), false));
            }

            esModel.setHotScore(0L);
            //TODO 3、查询品牌和分类的名字信息
            BrandEntity brand = brandService.getById(esModel.getBrandId());
            if (brand != null) {
                esModel.setBrandName(brand.getName());
                esModel.setBrandImg(brand.getLogo());
            }

            CategoryEntity category = categoryService.getById(esModel.getCatalogId());
            if (category != null) {
                esModel.setCatalogName(category.getName());
            }

            esModel.setAttrs(attrsList);
            return esModel;
        }).collect(Collectors.toList());

        //TODO 5、将数据发送给es进行保存；gulimall-search;

        R r = searchFeignService.productStatusUp(uoProducts);
        if(r.getCode() == 0){
            //远程调用成功
            //TODO 6、修改当前spu的状态
            baseMapper.updateSpuStatus(spuId, ProductConstant.StatusEnum.SPU_UP.getCode());
        }else {
            //远程调用失败
            log.error("商品上架远程调用失败,spuId={},返回:{}", spuId, r);
            throw new RuntimeException("商品上架ES保存失败: " + r.get("msg"));
        }

    }
}