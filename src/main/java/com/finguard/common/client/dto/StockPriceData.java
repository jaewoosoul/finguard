package com.finguard.common.client.dto;

import java.time.LocalDate;

/**
 * 외부 주가 API 응답 데이터 (KRX / 금융데이터거래소 연동 예정)
 */
public record StockPriceData(
        String stockCode,
        LocalDate tradeDate,
        Long closePrice,
        Long volume
) {
}
