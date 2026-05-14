package com.finguard.common.client.mock;

import com.finguard.common.client.StockApiClient;
import com.finguard.common.client.dto.StockPriceData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * 주가 API Mock 구현체
 *
 * TODO: KRX 또는 금융데이터거래소 실제 API 구현체로 교체 예정
 * 현재 더미 데이터는 DataInitializer에서 직접 DB에 적재합니다.
 */
@Slf4j
@Profile("mock")
@Component
public class MockStockApiClient implements StockApiClient {

    @Override
    public List<StockPriceData> fetchStockPrices(String stockCode, LocalDate from, LocalDate to) {
        log.info("[Mock] StockApiClient - 주가 데이터 요청: stockCode={}, from={}, to={}", stockCode, from, to);
        // TODO: 실제 API 연동 시 HTTP 클라이언트(RestClient / WebClient)로 교체
        return Collections.emptyList();
    }
}
