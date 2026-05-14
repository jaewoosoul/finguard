package com.finguard.deposit.dto;

import com.finguard.deposit.domain.DepositProduct;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "예금자보호 금융상품 응답")
public record DepositProductResponse(

        @Schema(description = "상품 ID", example = "1")
        Long id,

        @Schema(description = "금융회사명", example = "KB국민은행")
        String financialCompanyName,

        @Schema(description = "상품명", example = "KB 스타 정기예금")
        String productName,

        @Schema(description = "예금자보호 여부 (최대 5,000만원)", example = "true")
        boolean isProtected

) {
    public static DepositProductResponse from(DepositProduct product) {
        return new DepositProductResponse(
                product.getId(),
                product.getFinancialCompanyName(),
                product.getProductName(),
                product.isProtected()
        );
    }
}
