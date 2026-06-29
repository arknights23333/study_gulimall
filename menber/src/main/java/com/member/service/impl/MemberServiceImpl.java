package com.member.service.impl;

import com.common.exception.BizCodeEnume;
import com.common.exception.BizException;
import com.member.entity.MemberLevelEntity;
import com.member.service.MemberLevelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.common.utils.PageUtils;
import com.common.utils.Query;

import com.member.dao.MemberDao;
import com.member.entity.MemberEntity;
import com.member.service.MemberService;
import com.member.vo.MemberRegistVo;


@Service("memberService")
public class MemberServiceImpl extends ServiceImpl<MemberDao, MemberEntity> implements MemberService {

    @Autowired
    private MemberLevelService memberLevelService;

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        IPage<MemberEntity> page = this.page(
                new Query<MemberEntity>().getPage(params),
                new QueryWrapper<MemberEntity>()
        );

        return new PageUtils(page);
    }

    @Override
    public void checkUsernameUnique(String username) {
        Integer count = this.baseMapper.selectCount(
                new QueryWrapper<MemberEntity>().eq("username", username));
        if (count > 0) {
            throw new BizException(BizCodeEnume.USERNAME_EXISTS);
        }
    }

    @Override
    public void checkPhoneUnique(String phone) {
        Integer count = this.baseMapper.selectCount(
                new QueryWrapper<MemberEntity>().eq("mobile", phone));
        if (count > 0) {
            throw new BizException(BizCodeEnume.PHONE_EXISTS);
        }
    }

    @Override
    public void regist(MemberRegistVo vo) {
        // 1、校验用户名和手机号
        checkUsernameUnique(vo.getUserName());
        checkPhoneUnique(vo.getPhone());

        // 2、构建会员实体，保存
        MemberEntity member = new MemberEntity();
        member.setUsername(vo.getUserName());
        member.setPassword(DigestUtils.md5DigestAsHex(vo.getPassword().getBytes(StandardCharsets.UTF_8)));
        member.setMobile(vo.getPhone());
        member.setNickname(vo.getUserName());
        member.setCreateTime(new Date());
        MemberLevelEntity defaultLevel = memberLevelService.getDefaultLevel();
        member.setLevelId(defaultLevel.getId());
        member.setStatus(1);

        this.baseMapper.insert(member);
    }
}
