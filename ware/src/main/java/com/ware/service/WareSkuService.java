package com.ware.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.common.utils.PageUtils;
import com.ware.entity.WareSkuEntity;

import com.common.to.SkuHasStockVo;
import com.common.to.StockLockedTo;
import com.ware.vo.LockStockResult;
import com.ware.vo.WareSkuLockVo;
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
    boolean orderLockStock(WareSkuLockVo vo);

    /**
     * 解锁库存（根据 StockLockedTo 判断是否需要解锁）
     */
    void unlockStock(StockLockedTo to);
}

