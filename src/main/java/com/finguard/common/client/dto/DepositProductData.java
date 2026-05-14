package com.finguard.common.client.dto;

/**
 * 외부 금융상품 API 응답 데이터 (금융감독원 금융상품통합비교공시 API 연동 예정)
 */
public record DepositProductData(
        String financialCompanyName,
        String productName,
        boolean isProtected
) {
}
