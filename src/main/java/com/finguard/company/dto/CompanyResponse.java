package com.finguard.company.dto;

import com.finguard.company.domain.Company;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "기업 정보 응답")
public record CompanyResponse(

        @Schema(description = "기업 ID", example = "1")
        Long id,

        @Schema(description = "기업명", example = "삼성전자")
        String companyName,

        @Schema(description = "종목코드", example = "005930")
        String stockCode,

        @Schema(description = "상장 시장", example = "KOSPI")
        String market,

        @Schema(description = "등록일시")
        LocalDateTime createdAt

) {
    public static CompanyResponse from(Company company) {
        return new CompanyResponse(
                company.getId(),
                company.getCompanyName(),
                company.getStockCode(),
                company.getMarket(),
                company.getCreatedAt()
        );
    }
}
