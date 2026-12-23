package com.preber.erpgateway.swagger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(properties = {
        "erp.security.public-key-location=classpath:jwt/test-public.pem"
})
@ActiveProfiles("k8s")
class K8sSwaggerDisabledTest {

    @Autowired
    private ApplicationContext context;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        webTestClient = WebTestClient.bindToApplicationContext(context).build();
    }

    @Test
    @DisplayName("k8s 프로필에서는 Swagger 설정을 내려주지 않는다")
    void swaggerConfigIsNotServed() {
        webTestClient.get().uri("/v3/api-docs/swagger-config")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("k8s 프로필에서는 서비스 문서 라우트가 없다")
    void serviceDocsRouteIsAbsent() {
        webTestClient.get().uri("/docs/user")
                .exchange()
                .expectStatus().isNotFound();
    }
}
