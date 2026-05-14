package com.finguard.deposit.controller;

import com.finguard.common.dto.ApiResponse;
import com.finguard.deposit.dto.DepositProductResponse;
import com.finguard.deposit.service.DepositProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "Deposit", description = "예금자보호 금융상품 API")
@RestController
@RequestMapping("/api/deposit-products")
@RequiredArgsConstructor
public class DepositProductController {

    private final DepositProductService depositProductService;

    @Operation(
            summary = "예금자보호 금융상품 검색",
            description = """
                    금융회사명 또는 상품명 키워드로 예금자보호 금융상품을 검색합니다.

                    **예금자보호 안내:**
                    - 예금자보호법 적용 대상 상품은 금융회사 파산 시 1인당 최대 5,000만원 보호
                    - 보호 대상: 은행 예금, 증권사 CMA(RP형 일부), 보험사 보험금 등
                    - 비보호 대상: 주식, 펀드, ELS, 외화예금(일부) 등
                    """
    )
    @GetMapping
    public ApiResponse<List<DepositProductResponse>> searchDepositProducts(
            @Parameter(description = "검색 키워드 (금융회사명 또는 상품명)", example = "은행")
            @RequestParam(required = false) String keyword) {
        return ApiResponse.success(depositProductService.searchDepositProducts(keyword));
    }
}
