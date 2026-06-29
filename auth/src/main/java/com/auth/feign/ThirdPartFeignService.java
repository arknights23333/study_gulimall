package com.auth.feign;

import com.common.utils.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 远程调用第三方服务（thied-party 模块）
 */
@FeignClient("third-party")
public interface ThirdPartFeignService {

    /**
     * 发送短信验证码
     * @param phone 手机号
     */
    @GetMapping("/sms/sendCode")
    R sendCode(@RequestParam("phone") String phone);

    /**
     * 校验短信验证码（阿里云端比对）
     * @param phone 手机号
     * @param code  用户输入的验证码
     */
    @GetMapping("/sms/verifyCode")
    R verifyCode(@RequestParam("phone") String phone,
                 @RequestParam("code") String code);
}
