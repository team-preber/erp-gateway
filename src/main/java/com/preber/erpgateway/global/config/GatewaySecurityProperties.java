package com.preber.erpgateway.global.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.core.io.Resource;

import java.util.List;

/**
 * Gateway 1차 검증 설정
 * 값은 erp-common-security를 쓰는 서비스들과 같아야 함
 */
@ConfigurationProperties("erp.security")
public record GatewaySecurityProperties(
        Resource publicKeyLocation,
        String issuer,
        String audience,
        @DefaultValue("role") String roleClaim,
        @DefaultValue List<String> permitPaths
) {
}
