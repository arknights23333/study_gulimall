package com.auth.controller;

import com.auth.constant.AuthServerConstant;
import com.auth.feign.MemberFeignService;
import com.auth.feign.ThirdPartFeignService;
import com.auth.vo.UserLoginVo;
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

import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import com.alibaba.fastjson.TypeReference;

import java.util.HashMap;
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
    private MemberFeignService memberFeignService;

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
        // 1、JSR303 校验失败 → 携带错误信息重定向回注册页
        if (result.hasErrors()) {
            Map<String, String> errors = result.getFieldErrors().stream()
                    .collect(Collectors.toMap(FieldError::getField, FieldError::getDefaultMessage));
            redirectAttributes.addFlashAttribute("errors", errors);
            return "redirect:/reg.html";
        }

        // 2、远程调用 third-party 服务校验验证码
        R verifyResult = thirdPartFeignService.verifyCode(vo.getPhone(), vo.getCode());
        if (!"OK".equals(verifyResult.get("code"))) {
            Map<String, String> errors = new HashMap<>();
            errors.put("code", "验证码错误");
            redirectAttributes.addFlashAttribute("errors", errors);
            return "redirect:/reg.html";
        }

        // 3、远程调用 member 服务完成注册
        R registResult = memberFeignService.regist(vo);
        if (registResult.get("code") != null && (Integer) registResult.get("code") != 0) {
            Map<String, String> errors = new HashMap<>();
            errors.put("msg", (String) registResult.get("msg"));
            redirectAttributes.addFlashAttribute("errors", errors);
            return "redirect:/reg.html";
        }

        // 4、注册成功，重定向到登录页
        return "redirect:/login.html";
    }

    @GetMapping("/login.html")
    public String loginPage(HttpSession session) {
        // 已登录 → 跳回首页
        if (session.getAttribute(AuthServerConstant.LOGIN_USER) != null) {
            return "redirect:http://gulimall.com";
        }
        return "login";
    }

    @GetMapping("/reg.html")
    public String regPage() {
        return "reg";
    }

    /**
     * 用户登录
     * 登录成功后将用户信息放入 HttpSession，Spring Session 自动同步到 Redis。
     */
    @PostMapping("/login")
    public String login(UserLoginVo vo, RedirectAttributes redirectAttributes,
                        HttpSession session) {
        // 已登录 → 跳回首页
        if (session.getAttribute(AuthServerConstant.LOGIN_USER) != null) {
            return "redirect:http://gulimall.com";
        }
        // 远程调用 member 服务完成登录
        R login = memberFeignService.login(vo);
        if (login.getCode() == 0) {
            // 成功 → 将用户信息存入 Session（Spring Session 自动同步到 Redis）
            Map<String, Object> member = login.getData("member", new TypeReference<Map<String, Object>>() {});
            session.setAttribute(AuthServerConstant.LOGIN_USER, member);
            return "redirect:http://gulimall.com";
        } else {
            Map<String, String> errors = new HashMap<>();
            errors.put("msg", login.getData("msg", new TypeReference<String>() {}));
            redirectAttributes.addFlashAttribute("errors", errors);
            return "redirect:http://auth.gulimall.com/login.html";
        }
    }
}
