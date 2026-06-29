package com.auth.feign;

import com.auth.vo.UserLoginVo;
import com.auth.vo.UserRegistVo;
import com.common.utils.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 远程调用会员服务（member 模块）
 */
@FeignClient("member")
public interface MemberFeignService {

    /**
     * 调用 member 服务完成注册
     */
    @PostMapping("/member/member/regist")
    R regist(@RequestBody UserRegistVo vo);

    /**
     * 调用 member 服务完成登录
     */
    @PostMapping("/member/member/login")
    R login(@RequestBody UserLoginVo vo);
}
