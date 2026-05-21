package com.finguard;

import com.finguard.global.config.OpenDartProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * FinGuard - 공공 금융 데이터 기반 기업 리스크 분석 및 예금자보호 정보 제공 플랫폼
 *
 * 주요 기능:
 * - 기업 공시 데이터 기반 위험 신호 탐지 (룰 기반 → AI 모델 확장 예정)
 * - 주가 변동성 및 거래량 이상 징후 분석
 * - 예금자보호 금융상품 정보 조회
 */
@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(OpenDartProperties.class)
public class FinGuardApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinGuardApplication.class, args);
    }
}
