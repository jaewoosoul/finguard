package com.finguard.common.client;

import com.finguard.common.client.dto.AiRiskRequest;
import com.finguard.common.client.dto.AiRiskResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Slf4j
@Component
public class AiRiskApiClientImpl implements AiRiskApiClient {

    private final RestClient restClient;

    public AiRiskApiClientImpl(@Value("${ai.server.url:http://localhost:8000}") String aiServerUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(aiServerUrl)
                .build();
    }

    @Override
    public AiRiskResponse analyze(AiRiskRequest request) {
        try {
            return restClient.post()
                    .uri("/analyze")
                    .body(request)
                    .retrieve()
                    .body(AiRiskResponse.class);
        } catch (Exception e) {
            log.warn("[AI Server] 분석 요청 실패, 룰 기반으로 폴백: {}", e.getMessage());
            return null;
        }
    }
}
