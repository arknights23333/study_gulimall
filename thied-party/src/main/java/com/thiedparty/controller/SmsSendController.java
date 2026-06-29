package com.thiedparty.controller;

import com.aliyun.sdk.service.dypnsapi20170525.models.CheckSmsVerifyCodeResponseBody;
import com.aliyun.sdk.service.dypnsapi20170525.models.SendSmsVerifyCodeResponseBody;
import com.common.utils.R;
import com.thiedparty.component.SmsComponent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sms")
public class SmsSendController {

    @Autowired
    private SmsComponent smsComponent;

    @GetMapping("/sendCode")
    public R sendCode(@RequestParam("phone") String phone) {
        SendSmsVerifyCodeResponseBody body = smsComponent.sendSmsCode(phone);
        String code = body.getCode();
        String msg = body.getMessage();
        if ("OK".equals(code)) {
            return R.ok().put("bizId", body.getModel().getBizId());
        }
        return R.error(code + ": " + msg);
    }

    @GetMapping("/verifyCode")
    public R verifyCode(@RequestParam("phone") String phone,
                        @RequestParam("code") String code) {
        CheckSmsVerifyCodeResponseBody body = smsComponent.verifyCode(phone, code);
        String apiCode = body.getCode();
        if ("OK".equals(apiCode)) {
            if ("PASS".equals(body.getModel().getVerifyResult())) {
                return R.ok();
            }
            return R.error("验证码错误");
        }
        return R.error(apiCode + ": " + body.getMessage());
    }
}
