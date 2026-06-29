package com.thiedparty.component;

import com.aliyun.auth.credentials.Credential;
import com.aliyun.auth.credentials.provider.StaticCredentialProvider;
import com.aliyun.sdk.service.dypnsapi20170525.AsyncClient;
import com.aliyun.sdk.service.dypnsapi20170525.models.CheckSmsVerifyCodeRequest;
import com.aliyun.sdk.service.dypnsapi20170525.models.CheckSmsVerifyCodeResponse;
import com.aliyun.sdk.service.dypnsapi20170525.models.SendSmsVerifyCodeRequest;
import com.aliyun.sdk.service.dypnsapi20170525.models.SendSmsVerifyCodeResponse;
import darabonba.core.client.ClientOverrideConfiguration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class SmsComponent {

    @Value("${alibaba.cloud.access-key:}")
    private String accessKeyId;

    @Value("${alibaba.cloud.secret-key:}")
    private String accessKeySecret;

    private static final String SIGN_NAME = "速通互联验证码";
    private static final String TEMPLATE_CODE = "100001";
    private static final String ENDPOINT = "dypnsapi.aliyuncs.com";

    private AsyncClient buildClient() {
        StaticCredentialProvider provider = StaticCredentialProvider.create(
                Credential.builder()
                        .accessKeyId(accessKeyId)
                        .accessKeySecret(accessKeySecret)
                        .build()
        );
        return AsyncClient.builder()
                .region("cn-shanghai")
                .credentialsProvider(provider)
                .overrideConfiguration(
                        ClientOverrideConfiguration.create()
                                .setEndpointOverride(ENDPOINT)
                )
                .build();
    }

    public SendSmsVerifyCodeResponse sendSmsCode(String phone) {
        try (AsyncClient client = buildClient()) {
            SendSmsVerifyCodeRequest request = SendSmsVerifyCodeRequest.builder()
                    .phoneNumber("86" + phone)
                    .signName(SIGN_NAME)
                    .templateCode(TEMPLATE_CODE)
                    .templateParam("{\"code\":\"##code##\",\"min\":\"5\"}")
                    .build();

            SendSmsVerifyCodeResponse response = client.sendSmsVerifyCode(request).get();
            System.out.println("短信发送结果 -> Code: " + response.getBody().getCode()
                    + ", Msg: " + response.getBody().getMessage());
            return response;
        } catch (Exception e) {
            System.err.println("短信发送异常: " + e.getMessage());
            throw new RuntimeException("短信发送失败: " + e.getMessage(), e);
        }
    }

    public CheckSmsVerifyCodeResponse verifyCode(String phone, String code) {
        try (AsyncClient client = buildClient()) {
            CheckSmsVerifyCodeRequest request = CheckSmsVerifyCodeRequest.builder()
                    .phoneNumber("86" + phone)
                    .verifyCode(code)
                    .build();

            CheckSmsVerifyCodeResponse response = client.checkSmsVerifyCode(request).get();
            System.out.println("验证码校验结果 -> Code: " + response.getBody().getCode()
                    + ", Msg: " + response.getBody().getMessage());
            return response;
        } catch (Exception e) {
            System.err.println("验证码校验异常: " + e.getMessage());
            throw new RuntimeException("验证码校验失败: " + e.getMessage(), e);
        }
    }
}