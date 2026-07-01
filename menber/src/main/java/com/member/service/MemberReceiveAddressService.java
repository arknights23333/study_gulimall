package com.member.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.common.utils.PageUtils;
import com.member.entity.MemberReceiveAddressEntity;

import java.util.List;
import java.util.Map;

/**
 * 会员收货地址
 *
 * @author LiXuan
 * @email niceseason@example.com
 * @date 2026-05-22 16:58:28
 */
public interface MemberReceiveAddressService extends IService<MemberReceiveAddressEntity> {

    PageUtils queryPage(Map<String, Object> params);

    /**
     * 根据会员ID查询收货地址列表
     */
    List<MemberReceiveAddressEntity> getAddress(Long memberId);
}

