package com.thiedparty.controller;

import com.aliyun.sdk.service.dypnsapi20170525.models.CheckSmsVerifyCodeResponse;
import com.aliyun.sdk.service.dypnsapi20170525.models.CheckSmsVerifyCodeResponseBody;
import com.aliyun.sdk.service.dypnsapi20170525.models.SendSmsVerifyCodeResponse;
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
        SendSmsVerifyCodeResponse resp = smsComponent.sendSmsCode(phone);
        SendSmsVerifyCodeResponseBody body = resp.getBody();
        return R.ok()
                .put("code", body.getCode())
                .put("message", body.getMessage())
                .put("bizId", body.getModel() != null ? body.getModel().getBizId() : null)
                .put("requestId", body.getRequestId())
                .put("success", body.getSuccess());
    }

    @GetMapping("/verifyCode")
    public R verifyCode(@RequestParam("phone") String phone,
                        @RequestParam("code") String code) {
        CheckSmsVerifyCodeResponse resp = smsComponent.verifyCode(phone, code);
        CheckSmsVerifyCodeResponseBody body = resp.getBody();
        return R.ok()
                .put("code", body.getCode())
                .put("message", body.getMessage())
                .put("verifyResult", body.getModel() != null ? body.getModel().getVerifyResult() : null)
                .put("success", body.getSuccess());
    }
}