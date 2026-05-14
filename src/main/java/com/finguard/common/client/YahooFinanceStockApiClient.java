package com.finguard.common.client;

import com.finguard.common.client.dto.StockPriceData;
import com.finguard.common.client.dto.yahoo.YahooFinanceResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;

@Slf4j
@Primary
@Component
public class YahooFinanceStockApiClient implements StockApiClient {

    private static final String BASE_URL = "https://query1.finance.yahoo.com";
    private static final ZoneId KST = ZoneId.of("Asia/Seoul");

    private final RestClient restClient;

    public YahooFinanceStockApiClient() {
        this.restClient = RestClient.builder()
                .baseUrl(BASE_URL)
                .defaultHeader("User-Agent", "Mozilla/5.0")
                .build();
    }

    @Override
    public List<StockPriceData> fetchStockPrices(String stockCode, LocalDate from, LocalDate to) {
        String symbol = toYahooSymbol(stockCode);
        long period1 = from.atStartOfDay(KST).toEpochSecond();
        long period2 = to.plusDays(1).atStartOfDay(KST).toEpochSecond();

        try {
            YahooFinanceResponse response = restClient.get()
                    .uri(uri -> uri.path("/v8/finance/chart/{symbol}")
                            .queryParam("interval", "1d")
                            .queryParam("period1", period1)
                            .queryParam("period2", period2)
                            .build(symbol))
                    .retrieve()
                    .body(YahooFinanceResponse.class);

            return parse(stockCode, response);

        } catch (Exception e) {
            log.warn("[Yahoo Finance] 주가 조회 실패: stockCode={}, error={}", stockCode, e.getMessage());
            return Collections.emptyList();
        }
    }

    private List<StockPriceData> parse(String stockCode, YahooFinanceResponse response) {
        if (response == null || response.chart() == null
                || response.chart().result() == null || response.chart().result().isEmpty()) {
            return Collections.emptyList();
        }

        var result = response.chart().result().get(0);
        var timestamps = result.timestamp();
        var quote = result.indicators().quote().get(0);
        var closes = quote.close();
        var volumes = quote.volume();

        if (timestamps == null || closes == null || volumes == null) {
            return Collections.emptyList();
        }

        List<StockPriceData> data = new java.util.ArrayList<>();
        for (int i = 0; i < timestamps.size(); i++) {
            if (closes.get(i) == null || volumes.get(i) == null) continue;
            LocalDate date = Instant.ofEpochSecond(timestamps.get(i)).atZone(KST).toLocalDate();
            long close = Math.round(closes.get(i));
            data.add(new StockPriceData(stockCode, date, close, volumes.get(i)));
        }

        log.info("[Yahoo Finance] 주가 {}건 조회: stockCode={}, from={}, to={}",
                data.size(), stockCode, data.isEmpty() ? "-" : data.get(0).tradeDate(),
                data.isEmpty() ? "-" : data.get(data.size() - 1).tradeDate());
        return data;
    }

    // KOSPI → .KS, KOSDAQ → .KQ
    private String toYahooSymbol(String stockCode) {
        // 6자리 숫자 종목코드: 0으로 시작하면 KOSPI, 1/2/3/4/5/7로 시작하면 KOSDAQ 경향
        // Company의 market 정보를 받을 수 없으므로 KRX 규칙 기반 추정
        char first = stockCode.charAt(0);
        String suffix = (first == '0' || first == '6') ? ".KS" : ".KQ";
        return stockCode + suffix;
    }
}
