plugins {
    java
    id("org.springframework.boot") version "4.2.0"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.preber"
version = "0.0.1-SNAPSHOT"
description = "erp-gateway"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    mavenCentral()
}

extra["springCloudVersion"] = "2026.0.0"

// springdoc은 boot BOM에서 관리되지 않으므로 버전을 명시 (erp-common과 같은 버전)
val springdocVersion = "3.2.1"

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    implementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server")
    implementation("org.springframework.cloud:spring-cloud-starter-gateway-server-webflux")
    implementation("org.springframework.cloud:spring-cloud-starter-netflix-eureka-client")
    // 서비스별 API 문서를 모아 보는 Swagger UI
    implementation("org.springdoc:springdoc-openapi-starter-webflux-ui:${springdocVersion}")
    // 지표를 Prometheus 형식으로 변환해 /actuator/prometheus로 내보냄
    // erp-common-web은 Spring MVC 기반이라 Gateway(WebFlux)에서 쓸 수 없어 직접 추가
    runtimeOnly("io.micrometer:micrometer-registry-prometheus")
    testImplementation("org.springframework.boot:spring-boot-starter-actuator-test")
    testImplementation("org.springframework.boot:spring-boot-starter-security-oauth2-resource-server-test")
    testImplementation("io.projectreactor:reactor-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:${property("springCloudVersion")}")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}
