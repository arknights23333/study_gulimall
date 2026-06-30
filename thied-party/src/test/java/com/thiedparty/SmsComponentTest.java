package com.thiedparty;

import com.thiedparty.component.SmsComponent;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest
public class SmsComponentTest {

    @Autowired
    private SmsComponent smsComponent;

    /** 测试手机号，请填入你的手机号 */
    private static final String TEST_PHONE = "17724585737";

    @Test
    public void testSendSmsCode() {
        smsComponent.sendSmsCode(TEST_PHONE);
    }
}
