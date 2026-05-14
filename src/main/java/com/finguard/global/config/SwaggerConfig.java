package com.finguard.global.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("FinGuard API")
                        .description("""
                                ## FinGuard - 공공 금융 데이터 기반 기업 리스크 분석 플랫폼

                                공시 데이터, 주가 변동성, 거래량 이상 징후를 분석하여\s
                                기업 또는 금융상품의 위험 신호를 탐지하고 참고 정보를 제공합니다.

                                ### 위험도 분류 기준
                                - **안정 (STABLE)**: 0~39점
                                - **주의 (CAUTION)**: 40~69점
                                - **위험 (DANGER)**: 70~100점
                                """)
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("FinGuard")
                                .email("contact@finguard.com")))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("로컬 개발 서버")
                ));
    }
}
