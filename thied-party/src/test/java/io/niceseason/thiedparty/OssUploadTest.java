package io.niceseason.thiedparty;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSException;
import com.aliyun.oss.model.PutObjectRequest;
import com.aliyun.oss.model.PutObjectResult;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.File;

@RunWith(SpringRunner.class)
@SpringBootTest
public class OssUploadTest {

    @Autowired
    private OSS ossClient;

    @Value("${spring.cloud.alicloud.oss.bucket:study-gulimall-1145}")
    private String bucket;

    @Test
    public void testUpload() {
        String objectName = "c.png";
        String filePath = "D:/dsektop/java_project/study_gulimall/c.png";
        try {
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucket, objectName, new File(filePath));
            PutObjectResult result = ossClient.putObject(putObjectRequest);
            System.out.println("上传成功: " + objectName + " -> bucket: " + bucket);
        } catch (OSSException e) {
            System.err.println("上传失败: " + e.getErrorMessage());
        }
    }
}
