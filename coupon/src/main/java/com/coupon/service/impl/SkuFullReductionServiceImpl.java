package com.coupon.service.impl;

import com.common.to.MemberPriceTo;
import com.common.to.SkuReductionTo;
import com.coupon.entity.MemberPriceEntity;
import com.coupon.entity.SkuLadderEntity;
import com.coupon.service.MemberPriceService;
import com.coupon.service.SkuLadderService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.utils.PageUtils;
import com.common.utils.Query;

import com.coupon.dao.SkuFullReductionDao;
import com.coupon.entity.SkuFullReductionEntity;
import com.coupon.service.SkuFullReductionService;


@Service("skuFullReductionService")
public class SkuFullReductionServiceImpl extends ServiceImpl<SkuFullReductionDao, SkuFullReductionEntity> implements SkuFullReductionService {

    @Autowired
    SkuLadderService skuLadderService;

    @Autowired
    MemberPriceService memberPriceService;
    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<SkuFullReductionEntity> page = this.page(
                new Query<SkuFullReductionEntity>().getPage(params),
                new QueryWrapper<SkuFullReductionEntity>()
        );

        return new PageUtils(page);
    }

    @Override
    public void saveSkuReduction(SkuReductionTo reductionTo) {
        // 满几件打几折：满件数和折扣有意义才保存
        if(reductionTo.getFullCount() != null && reductionTo.getFullCount() > 0
                && reductionTo.getDiscount() != null && reductionTo.getDiscount().compareTo(BigDecimal.ZERO) > 0){
            SkuLadderEntity skuLadderEntity = new SkuLadderEntity();
            skuLadderEntity.setSkuId(reductionTo.getSkuId());
            skuLadderEntity.setFullCount(reductionTo.getFullCount());
            skuLadderEntity.setDiscount(reductionTo.getDiscount());
            skuLadderEntity.setAddOther(reductionTo.getCountStatus());
            skuLadderService.save(skuLadderEntity);
        }

        // 满多少减多少：满减金额有意义才保存
        if(reductionTo.getFullPrice() != null && reductionTo.getFullPrice().compareTo(BigDecimal.ZERO) > 0
                && reductionTo.getReducePrice() != null && reductionTo.getReducePrice().compareTo(BigDecimal.ZERO) > 0){
            SkuFullReductionEntity reductionEntity = new SkuFullReductionEntity();
            BeanUtils.copyProperties(reductionTo, reductionEntity);
            this.save(reductionEntity);
        }

        // 会员价
        List<MemberPriceTo> memberPrice = reductionTo.getMemberPrice();
        if(memberPrice != null && !memberPrice.isEmpty()){
            List<MemberPriceEntity> collect = memberPrice.stream()
                .filter(item -> item.getPrice() != null && item.getPrice().compareTo(BigDecimal.ZERO) > 0)
                .map(item -> {
                    MemberPriceEntity priceEntity = new MemberPriceEntity();
                    priceEntity.setSkuId(reductionTo.getSkuId());
                    priceEntity.setMemberLevelId(item.getId());
                    priceEntity.setMemberLevelName(item.getName());
                    priceEntity.setMemberPrice(item.getPrice());
                    priceEntity.setAddOther(1);
                    return priceEntity;
                }).collect(Collectors.toList());
            memberPriceService.saveBatch(collect);
        }

    }

}