package com.ware.service.impl;

import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.utils.PageUtils;
import com.common.utils.Query;
import org.apache.commons.lang.StringUtils;

import com.ware.dao.WareInfoDao;
import com.ware.entity.WareInfoEntity;
import com.ware.service.WareInfoService;
import com.ware.vo.FareVo;
import com.ware.vo.MemberAddressVo;


@Service("wareInfoService")
public class WareInfoServiceImpl extends ServiceImpl<WareInfoDao, WareInfoEntity> implements WareInfoService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        QueryWrapper<WareInfoEntity> wrapper = new QueryWrapper<>();

        String key = (String) params.get("key");
        if (!StringUtils.isEmpty(key)) {
            wrapper.eq("id", key).or().like("name", key);
        }

        IPage<WareInfoEntity> page = this.page(
                new Query<WareInfoEntity>().getPage(params),
                wrapper
        );

        return new PageUtils(page);
    }

    @Override
    public FareVo getFare(Long addrId) {
        FareVo fareVo = new FareVo();
        MemberAddressVo addressVo = new MemberAddressVo();
        addressVo.setId(addrId);
        fareVo.setAddress(addressVo);
        fareVo.setFare(new BigDecimal("10"));
        return fareVo;
    }

}