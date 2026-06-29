package com.auth.controller;

import com.auth.constant.AuthServerConstant;
import com.auth.feign.ThirdPartFeignService;
import com.auth.vo.UserRegistVo;
import com.common.exception.BizCodeEnume;
import com.common.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.validation.FieldError;

import javax.validation.Valid;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 登录/注册页面控制器
 */
@Controller
public class LoginController {

    @Autowired
    private ThirdPartFeignService thirdPartFeignService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 发送短信验证码（接收前端请求，Feign 调用第三方服务）
     * @param phone 手机号
     */
    @ResponseBody
    @GetMapping("/sms/sendcode")
    public R sendCode(@RequestParam("phone") String phone) {
        // 接口防刷：同一手机号60秒内只能发一次
        String redisKey = AuthServerConstant.SMS_CODE_CACHE_PREFIX + phone;
        String limit = stringRedisTemplate.opsForValue().get(redisKey);
        if (limit != null) {
            return R.error(BizCodeEnume.SMS_CODE_EXCEPTION.getCode(), BizCodeEnume.SMS_CODE_EXCEPTION.getMsg());
        }
        // 设置60秒过期，占住位置
        stringRedisTemplate.opsForValue().set(redisKey, "1", 60, TimeUnit.SECONDS);
        return thirdPartFeignService.sendCode(phone);
    }

    /**
     * 用户注册
     * @param vo     注册表单数据，JSR303 校验
     * @param result 校验结果
     */
    @PostMapping("/regist")
    public String regist(@Valid UserRegistVo vo, BindingResult result,
                         RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            // 收集校验错误 → 用 Flash 属性跨 redirect 传递（Model 对 redirect 无效）
            Map<String, String> errors = result.getFieldErrors().stream()
                    .collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage));
            redirectAttributes.addFlashAttribute("errors", errors);
            return "redirect:/reg.html";
        }
        // TODO 调阿里云 CheckSmsVerifyCode 校验验证码
        // TODO 调用 member 服务完成注册
        // TODO 分布式session问题：RedirectAttributes 用 Session 存 Flash 属性，
        //      多节点时需解决 session 共享（Spring Session / Redis）
        // 注册成功，重定向到登录页
        return "redirect:/login.html";
    }

    @GetMapping("/login.html")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/reg.html")
    public String regPage() {
        return "reg";
    }
}
