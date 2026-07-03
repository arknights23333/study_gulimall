package com.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.common.utils.PageUtils;
import com.product.entity.SpuInfoDescEntity;
import com.product.entity.SpuInfoEntity;
import com.product.vo.SpuSaveVo;

import java.util.Map;

/**
 * spu淇℃伅
 *
 * @author LiXuan
 * @email niceseason@example.com
 * @date 2026-05-18 17:36:59
 */
public interface SpuInfoService extends IService<SpuInfoEntity> {

    PageUtils queryPage(Map<String, Object> params);

    /**
     * 鏂板鍟嗗搧锛堝惈 SPU 鍩虹淇℃伅銆佸浘鐗囥€佸睘鎬с€丼KU銆佺Н鍒嗐€佹弧鍑忋€佷細鍛樹环锛?
     */
    public void saveSpuInfo(SpuSaveVo vo);
    public void saveBaseSpuInfo(SpuInfoEntity spuInfo);


    PageUtils queryPageByCondition(Map<String, Object> params);

    void upSpu(Long spuId);
    void up(Long spuId);

    SpuInfoEntity getSpuInfoBySkuId(Long skuId);
}

