package com.member.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.common.utils.PageUtils;
import com.member.entity.MemberEntity;

import java.util.Map;

/**
 * 会员
 *
 * @author LiXuan
 * @email niceseason@example.com
 * @date 2026-05-22 16:58:28
 */
public interface MemberService extends IService<MemberEntity> {

    PageUtils queryPage(Map<String, Object> params);
}

