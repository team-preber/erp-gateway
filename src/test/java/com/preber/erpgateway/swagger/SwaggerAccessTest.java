package com.preber.erpgateway.swagger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(properties = {
        "erp.security.public-key-location=classpath:jwt/test-public.pem",
        // 테스트에서는 Eureka 서버에 연결하지 않음. 문서 라우트는 등록된 인스턴스가 없어 503을 반환
        "eureka.client.enabled=false"
})
class SwaggerAccessTest {

    @Autowired
    private ApplicationContext context;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        webTestClient = WebTestClient.bindToApplicationContext(context).build();
    }

    @Test
    @DisplayName("토큰 없이 Swagger 설정을 조회하면 서비스별 문서 주소가 내려온다")
    void swaggerConfigWithoutToken() {
        webTestClient.get().uri("/v3/api-docs/swagger-config")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.urls[?(@.name == 'user')].url").isEqualTo("/docs/user")
                .jsonPath("$.urls[?(@.name == 'item')].url").isEqualTo("/docs/item")
                .jsonPath("$.urls[?(@.name == 'inventory')].url").isEqualTo("/docs/inventory")
                .jsonPath("$.urls[?(@.name == 'procurement')].url").isEqualTo("/docs/procurement")
                .jsonPath("$.urls[?(@.name == 'sales')].url").isEqualTo("/docs/sales");
    }

    @Test
    @DisplayName("토큰 없이 Swagger UI에 접근하면 401이 아니라 UI 페이지로 이동한다")
    void swaggerUiWithoutToken() {
        webTestClient.get().uri("/swagger-ui.html")
                .exchange()
                .expectStatus().is3xxRedirection();
    }

    @Test
    @DisplayName("토큰 없이 서비스 문서 라우트를 호출하면 인증을 거치지 않고 서비스로 넘긴다")
    void serviceDocsWithoutToken() {
        webTestClient.get().uri("/docs/user")
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
    }

    @Test
    @DisplayName("문서 경로가 아닌 API는 토큰 없이 호출하면 401을 반환한다")
    void apiWithoutToken() {
        webTestClient.get().uri("/api/v1/users/me")
                .exchange()
                .expectStatus().isUnauthorized();
    }
}
