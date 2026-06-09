package com.product;

import com.aliyun.oss.OSS;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;

@RunWith(SpringRunner.class)
@SpringBootTest
public class OssUploadTest {

    @Autowired
    private OSS oss;

    @Test
    public void testUpload() throws Exception {

        String bucketName = "study-gulimall-1145";
        String objectName = "A.jpg";

        File file = new File("D:/dsektop/java_project/study_gulimall/a.jpg");

        if (!file.exists()) {
            System.out.println("文件不存在: " + file.getAbsolutePath());
            return;
        }

        try (InputStream inputStream = new FileInputStream(file)) {

            oss.putObject(bucketName, objectName, inputStream);

            System.out.println("上传成功: " + objectName);

        }
    }
}