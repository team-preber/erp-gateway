package com.preber.erpgateway;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.test.context.ActiveProfiles;

import reactor.core.publisher.Mono;

@SpringBootTest(properties = {
        // 테스트 전용 공개키. 개발 키, 서버 키와 다른 키이며 src/test에만 있어 배포 이미지에 들어가지 않음
        "erp.security.public-key-location=classpath:jwt/test-public.pem"
})
@ActiveProfiles("k8s")
class K8sProfileRouteTest {

    @Autowired
    private RouteLocator routeLocator;

    @Test
    @DisplayName("k8s 프로필에서는 모든 라우트가 Eureka 대신 쿠버네티스 Service 주소로 향한다")
    void routesUseKubernetesServiceAddresses() {
        Map<String, URI> uris = routeLocator.getRoutes()
                .collectMap(Route::getId, Route::getUri)
                .block();

        assertThat(uris).containsExactlyInAnyOrderEntriesOf(Map.of(
                "erp-user", URI.create("http://erp-user:8081"),
                "erp-item", URI.create("http://erp-item:8082"),
                "erp-inventory", URI.create("http://erp-inventory:8083"),
                "erp-procurement", URI.create("http://erp-procurement:8084"),
                "erp-sales", URI.create("http://erp-sales:8085")));
        assertThat(uris.values().stream().map(URI::getScheme).collect(Collectors.toSet()))
                .doesNotContain("lb");
    }

    // k8s 프로필의 routes는 application.yml의 라우트 목록을 통째로 대체하므로 경로가 빠지지 않았는지 확인
    @ParameterizedTest(name = "{0} → {1}")
    @CsvSource({
            "/api/v1/auth/login, erp-user",
            "/api/v1/admin/users/1, erp-user",
            "/api/v1/items/1, erp-item",
            "/api/v1/categories, erp-item",
            "/api/v1/admin/item-snapshots/sync, erp-item",
            "/api/v1/stocks, erp-inventory",
            "/api/v1/stock-movements, erp-inventory",
            "/api/v1/dashboard/overview, erp-inventory",
            "/api/v1/dashboard/charts/recent-activity, erp-inventory",
            "/api/v1/purchase-orders, erp-procurement",
            "/api/v1/sales-orders/pending, erp-sales"
    })
    @DisplayName("k8s 프로필에서도 경로마다 기본 설정과 같은 서비스로 라우팅된다")
    void pathRoutesToService(String path, String expectedRouteId) {
        MockServerWebExchange exchange = MockServerWebExchange.from(MockServerHttpRequest.get(path).build());

        String routeId = routeLocator.getRoutes()
                .concatMap(route -> Mono.from(route.getPredicate().apply(exchange))
                        .filter(Boolean::booleanValue)
                        .map(matched -> route.getId()))
                .next()
                .block();

        assertThat(routeId).isEqualTo(expectedRouteId);
    }
}
