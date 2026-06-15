package com.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.common.utils.PageUtils;
import com.product.entity.SpuInfoDescEntity;
import com.product.entity.SpuInfoEntity;
import com.product.vo.SpuSaveVo;

import java.util.Map;

/**
 * spu信息
 *
 * @author LiXuan
 * @email niceseason@example.com
 * @date 2026-05-18 17:36:59
 */
public interface SpuInfoService extends IService<SpuInfoEntity> {

    PageUtils queryPage(Map<String, Object> params);

    /**
     * 新增商品（含 SPU 基础信息、图片、属性、SKU、积分、满减、会员价）
     */
    public void saveSpuInfo(SpuSaveVo vo);
    public void saveBaseSpuInfo(SpuInfoEntity spuInfo);


    PageUtils queryPageByCondition(Map<String, Object> params);

    void upSpu(Long spuId);
}

