package com.finguard.stock.controller;

import com.finguard.common.client.StockApiClient;
import com.finguard.common.client.dto.StockPriceData;
import com.finguard.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Stock", description = "실시간 주가 조회 API (Yahoo Finance)")
@RestController
@RequestMapping("/api/stocks")
@RequiredArgsConstructor
public class StockPriceController {

    private final StockApiClient stockApiClient;

    @Operation(
            summary = "실시간 주가 조회",
            description = "종목코드와 기간으로 Yahoo Finance에서 실시간 주가 데이터를 조회합니다."
    )
    @GetMapping("/{stockCode}/prices")
    public ApiResponse<List<StockPriceData>> getStockPrices(
            @Parameter(description = "종목코드", example = "005930") @PathVariable String stockCode,
            @Parameter(description = "조회 시작일 (yyyy-MM-dd)", example = "2025-01-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "조회 종료일 (yyyy-MM-dd)", example = "2025-05-11")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        List<StockPriceData> prices = stockApiClient.fetchStockPrices(stockCode, from, to);
        return ApiResponse.success(prices);
    }
}
