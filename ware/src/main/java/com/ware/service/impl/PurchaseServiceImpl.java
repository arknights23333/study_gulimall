package com.ware.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.utils.PageUtils;
import com.common.utils.Query;

import com.ware.constant.WareConstant;
import com.ware.constant.WareConstant.PurchaseStatusEnum;
import com.ware.constant.WareConstant.PurchaseDetailsStatusEnum;
import com.ware.dao.PurchaseDao;
import com.ware.entity.PurchaseDetailEntity;
import com.ware.entity.PurchaseEntity;
import com.ware.service.PurchaseDetailService;
import com.ware.service.PurchaseService;
import com.ware.vo.MergeVo;


@Service("purchaseService")
public class PurchaseServiceImpl extends ServiceImpl<PurchaseDao, PurchaseEntity> implements PurchaseService {

    @Autowired
    private PurchaseDetailService detailService;

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<PurchaseEntity> page = this.page(
                new Query<PurchaseEntity>().getPage(params),
                new QueryWrapper<PurchaseEntity>()
        );

        return new PageUtils(page);
    }

    @Override
    public PageUtils queryPageUnreceivePurchase(Map<String, Object> params) {
        QueryWrapper<PurchaseEntity> wrapper = new QueryWrapper<>();
        wrapper.in("status", 0, 1);

        IPage<PurchaseEntity> page = this.page(
                new Query<PurchaseEntity>().getPage(params),
                wrapper
        );

        return new PageUtils(page);
    }

    @Transactional
    @Override
    public void mergePurchase(MergeVo mergeVo) {
        Long purchaseId = mergeVo.getPurchaseId();
        if (purchaseId == null) {
            // 没有选择任何采购单，自动创建
            PurchaseEntity purchaseEntity = new PurchaseEntity();
            purchaseEntity.setStatus(WareConstant.PurchaseStatusEnum.CREATED.getCode());
            purchaseEntity.setCreateTime(new Date());
            purchaseEntity.setUpdateTime(new Date());
            this.save(purchaseEntity);
            purchaseId = purchaseEntity.getId();
        }

        List<Long> items = mergeVo.getItems();
        Long finalPurchaseId = purchaseId;
        List<PurchaseDetailEntity> collect = items.stream().map(i -> {
            PurchaseDetailEntity detailEntity = new PurchaseDetailEntity();
            detailEntity.setId(i);
            detailEntity.setPurchaseId(finalPurchaseId);
            detailEntity.setStatus(WareConstant.PurchaseDetailsStatusEnum.ASSIGNED.getCode());
            return detailEntity;
        }).collect(Collectors.toList());

        detailService.updateBatchById(collect);
    }

    @Override
    public void savePurchase(PurchaseEntity purchase) {
        purchase.setStatus(WareConstant.PurchaseStatusEnum.CREATED.getCode());
        purchase.setCreateTime(new Date());
        purchase.setUpdateTime(new Date());
        this.save(purchase);
    }

    @Transactional
    @Override
    public void received(List<Long> ids) {
        // 1. 确认采购单状态是新建或已分配，改为已领取
        List<PurchaseEntity> purchaseList = ids.stream().map(id -> {
            PurchaseEntity byId = this.getById(id);
            if (byId == null) return null;
            if (byId.getStatus() == PurchaseStatusEnum.CREATED.getCode()
                    || byId.getStatus() == PurchaseStatusEnum.ASSIGNED.getCode()) {
                byId.setStatus(PurchaseStatusEnum.RECEIVE.getCode());
                byId.setUpdateTime(new Date());
                return byId;
            }
            return null;
        }).filter(item -> item != null).collect(Collectors.toList());

        if (!purchaseList.isEmpty()) {
            this.updateBatchById(purchaseList);
        }

        // 2. 改变采购项的状态
        List<Long> purchaseIds = purchaseList.stream()
                .map(PurchaseEntity::getId).collect(Collectors.toList());

        if (!purchaseIds.isEmpty()) {
            List<PurchaseDetailEntity> detailList = detailService.list(
                    new QueryWrapper<PurchaseDetailEntity>().in("purchase_id", purchaseIds)
            );
            List<PurchaseDetailEntity> detailEntities = detailList.stream().map(entity -> {
                PurchaseDetailEntity detail = new PurchaseDetailEntity();
                detail.setId(entity.getId());
                detail.setStatus(PurchaseDetailsStatusEnum.RECEIVE.getCode());
                return detail;
            }).collect(Collectors.toList());

            if (!detailEntities.isEmpty()) {
                detailService.updateBatchById(detailEntities);
            }
        }
    }

}