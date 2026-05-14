package com.finguard.common.client;

import com.finguard.common.client.dto.StockPriceData;

import java.time.LocalDate;
import java.util.List;

/**
 * 주가 데이터 외부 API 클라이언트 인터페이스
 *
 * <p>향후 연동 대상:
 * <ul>
 *   <li>KRX 한국거래소 Open API</li>
 *   <li>금융데이터거래소 (FinanceData)</li>
 * </ul>
 * 현재는 Mock 구현체({@link com.finguard.common.client.mock.MockStockApiClient})를 사용합니다.
 */
public interface StockApiClient {

    /**
     * 특정 종목의 기간별 주가 데이터를 조회합니다.
     *
     * @param stockCode 종목코드 (예: "005930")
     * @param from      조회 시작일
     * @param to        조회 종료일
     * @return 주가 데이터 목록
     */
    List<StockPriceData> fetchStockPrices(String stockCode, LocalDate from, LocalDate to);
}
