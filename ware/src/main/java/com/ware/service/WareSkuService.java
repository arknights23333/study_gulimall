package com.ware.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.common.utils.PageUtils;
import com.ware.entity.WareSkuEntity;

import com.common.to.SkuHasStockVo;
import java.util.List;
import java.util.Map;

/**
 * 閸熷棗鎼ф惔鎾崇摠
 *
 * @author LiXuan
 * @email niceseason@example.com
 * @date 2026-05-21 19:57:28
 */
public interface WareSkuService extends IService<WareSkuEntity> {

    PageUtils queryPage(Map<String, Object> params);
    List<SkuHasStockVo> getSkusHasStock(List<Long> skuIds);
}

