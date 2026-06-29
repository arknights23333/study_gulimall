package com.member.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.common.utils.PageUtils;
import com.member.entity.MemberEntity;
import com.member.vo.MemberLoginVo;
import com.member.vo.MemberRegistVo;

import java.util.Map;

public interface MemberService extends IService<MemberEntity> {

    PageUtils queryPage(Map<String, Object> params);

    void regist(MemberRegistVo vo);

    void checkUsernameUnique(String username);

    void checkPhoneUnique(String phone);

    /**
     * 登录：账号可以是用户名或手机号，密码用 BCrypt 匹配
     * @return 登录成功返回 MemberEntity，失败返回 null
     */
    MemberEntity login(MemberLoginVo vo);
}
