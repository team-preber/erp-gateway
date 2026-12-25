package com.preber.erpgateway.metrics;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.micrometer.metrics.test.autoconfigure.AutoConfigureMetrics;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "erp.security.public-key-location=classpath:jwt/test-public.pem",
        // 테스트에서는 Eureka 서버에 연결하지 않음. 라우트는 등록된 인스턴스가 없어 503을 반환
        "eureka.client.enabled=false"
})
// 테스트에서는 지표 내보내기가 기본으로 꺼져 있어 켬
@AutoConfigureMetrics
class MetricsEndpointTest {

    @LocalServerPort
    private int port;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        webTestClient = WebTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    @Test
    @DisplayName("토큰 없이 지표를 조회하면 application 태그가 붙은 JVM 지표가 내려온다")
    void jvmMetricsWithoutToken() {
        assertThat(scrape().lines())
                .anyMatch(line -> line.startsWith("jvm_memory_used_bytes{")
                        && line.contains("application=\"erp-gateway\""));
    }

    @Test
    @DisplayName("라우트를 거친 요청은 라우트별 지표로 집계된다")
    void routeMetrics() {
        webTestClient.get().uri("/docs/user")
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);

        assertThat(scrape().lines())
                .anyMatch(line -> line.startsWith("spring_cloud_gateway_requests_seconds_count{")
                        && line.contains("routeId=\"erp-user-docs\""));
    }

    @Test
    @DisplayName("지표와 상태 확인 외의 Actuator 경로는 토큰 없이 호출하면 401을 반환한다")
    void otherActuatorEndpointWithoutToken() {
        webTestClient.get().uri("/actuator/gateway/routes")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    private String scrape() {
        return webTestClient.get().uri("/actuator/prometheus")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .returnResult()
                .getResponseBody();
    }
}
