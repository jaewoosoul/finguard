package com.finguard.common.client.mock;

import com.finguard.common.client.DisclosureApiClient;
import com.finguard.common.client.dto.DisclosureData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * 공시 API Mock 구현체
 *
 * TODO: 금융감독원 OpenDART API 실제 구현체로 교체 예정
 * - API 문서: https://opendart.fss.or.kr/guide/main.do
 * - 인증키 발급 후 application.yml에 finguard.dart.api-key 설정
 */
@Slf4j
@Profile("mock")
@Component
public class MockDisclosureApiClient implements DisclosureApiClient {

    @Override
    public List<DisclosureData> fetchDisclosures(String stockCode, LocalDate from, LocalDate to) {
        log.info("[Mock] DisclosureApiClient - 공시 데이터 요청: stockCode={}, from={}, to={}", stockCode, from, to);
        // TODO: OpenDART API 연동
        return Collections.emptyList();
    }
}
