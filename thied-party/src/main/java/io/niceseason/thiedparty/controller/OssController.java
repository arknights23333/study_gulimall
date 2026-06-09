package io.niceseason.thiedparty.controller;

import com.aliyun.oss.OSS;
import com.aliyun.oss.common.utils.BinaryUtil;
import com.aliyun.oss.model.MatchMode;
import com.aliyun.oss.model.PolicyConditions;
import com.common.utils.R;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("thirdparty/oss")
public class OssController {

    @Autowired
    private OSS ossClient;

    @Value("${alibaba.cloud.oss.bucket:study-gulimall-1145}")
    private String bucket;

    @Value("${alibaba.cloud.access-key}")
    private String accessId;

    @Value("${alibaba.cloud.secret-key}")
    private String accessKey;

    @Value("${alibaba.cloud.oss.endpoint:oss-cn-beijing.aliyuncs.com}")
    private String endpoint;

    /**
     * 生成服务端签名直传 Policy
     */
    @GetMapping("/policy")
    public R policy() {
        // host 格式：https://bucket.endpoint
        String host = "https://" + bucket + "." + endpoint;
        // 用户上传文件时指定的前缀（可按日期分目录）
        String dir = new SimpleDateFormat("yyyy-MM-dd").format(new Date()) + "/";

        try {
            long expireEndTime = System.currentTimeMillis() + 3600 * 1000; // 1小时过期
            Date expiration = new Date(expireEndTime);

            PolicyConditions policyConds = new PolicyConditions();
            policyConds.addConditionItem(PolicyConditions.COND_CONTENT_LENGTH_RANGE, 0, 1048576000);
            policyConds.addConditionItem(MatchMode.StartWith, PolicyConditions.COND_KEY, dir);

            String postPolicy = ossClient.generatePostPolicy(expiration, policyConds);
            byte[] binaryData = postPolicy.getBytes(StandardCharsets.UTF_8);
            String encodedPolicy = BinaryUtil.toBase64String(binaryData);

            // 用 SecretKey 对 policy 做 HMAC-SHA1 签名
            String postSignature = calculateSignature(accessKey, encodedPolicy);

            Map<String, String> respMap = new LinkedHashMap<>();
            respMap.put("accessid", accessId);
            respMap.put("policy", encodedPolicy);
            respMap.put("signature", postSignature);
            respMap.put("dir", dir);
            respMap.put("host", host);
            respMap.put("expire", String.valueOf(expireEndTime / 1000));
            return R.ok().put("data",respMap);
        } catch (Exception e) {
            throw new RuntimeException("生成OSS签名失败", e);
        }
    }

    private String calculateSignature(String key, String policy) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA1");
        mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA1"));
        byte[] signData = mac.doFinal(policy.getBytes(StandardCharsets.UTF_8));
        return BinaryUtil.toBase64String(signData);
    }
}
