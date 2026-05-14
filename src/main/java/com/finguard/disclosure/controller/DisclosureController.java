package com.finguard.disclosure.controller;

import com.finguard.common.client.DisclosureApiClient;
import com.finguard.common.client.dto.DisclosureData;
import com.finguard.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Disclosure", description = "OpenDART 공시 조회 API")
@RestController
@RequestMapping("/api/disclosures")
@RequiredArgsConstructor
public class DisclosureController {

    private final DisclosureApiClient disclosureApiClient;

    @Operation(
            summary = "공시 목록 조회",
            description = "종목코드와 기간으로 OpenDART 실시간 공시 목록을 조회합니다."
    )
    @GetMapping
    public ApiResponse<List<DisclosureData>> getDisclosures(
            @Parameter(description = "종목코드", example = "005930") @RequestParam String stockCode,
            @Parameter(description = "조회 시작일 (yyyy-MM-dd)", example = "2025-01-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @Parameter(description = "조회 종료일 (yyyy-MM-dd)", example = "2025-05-11")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        List<DisclosureData> result = disclosureApiClient.fetchDisclosures(stockCode, from, to);
        return ApiResponse.success(result);
    }
}
