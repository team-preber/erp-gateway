package com.preber.erpgateway;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        // 테스트 전용 공개키. 개발 키, 서버 키와 다른 키이며 src/test에만 있어 배포 이미지에 들어가지 않음
        "erp.security.public-key-location=classpath:jwt/test-public.pem",
        // 테스트에서는 Eureka 서버에 연결하지 않음
        "eureka.client.enabled=false"
})
class ErpGatewayApplicationTests {

    @Test
    void contextLoads() {
    }

}
