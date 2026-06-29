package com.member.service.impl;

import com.member.entity.MemberLevelEntity;
import com.member.exception.PhoneExsitException;
import com.member.exception.UsernameExistException;
import com.member.service.MemberLevelService;
import com.member.vo.MemberLoginVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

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
            throw new UsernameExistException();
        }
    }

    @Override
    public void checkPhoneUnique(String phone) {
        Integer count = this.baseMapper.selectCount(
                new QueryWrapper<MemberEntity>().eq("mobile", phone));
        if (count > 0) {
            throw new PhoneExsitException();
        }
    }

    @Override
    public void regist(MemberRegistVo vo) {
        // 1、校验用户名和手机号
        checkUsernameUnique(vo.getUserName());
        checkPhoneUnique(vo.getPhone());

        // 2、构建会员实体，BCrypt 加密
        MemberEntity member = new MemberEntity();
        member.setUsername(vo.getUserName());
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        member.setPassword(passwordEncoder.encode(vo.getPassword()));
        member.setMobile(vo.getPhone());
        member.setNickname(vo.getUserName());
        member.setCreateTime(new Date());
        MemberLevelEntity defaultLevel = memberLevelService.getDefaultLevel();
        member.setLevelId(defaultLevel.getId());
        member.setStatus(1);

        this.baseMapper.insert(member);
    }

    @Override
    public MemberEntity login(MemberLoginVo vo) {
        String loginacct = vo.getLoginacct();
        String password = vo.getPassword();

        // 1、去数据库查询：账号可能是用户名或手机号
        MemberEntity entity = this.baseMapper.selectOne(
                new QueryWrapper<MemberEntity>()
                        .eq("username", loginacct)
                        .or()
                        .eq("mobile", loginacct));
        if (entity == null) {
            return null;
        }

        // 2、BCrypt 密码匹配
        String passwordDb = entity.getPassword();
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        boolean matches = passwordEncoder.matches(password, passwordDb);
        if (matches) {
            return entity;
        } else {
            return null;
        }
    }
}
