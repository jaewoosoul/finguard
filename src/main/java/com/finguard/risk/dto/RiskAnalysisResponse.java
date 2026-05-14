package com.finguard.risk.dto;

import com.finguard.risk.domain.RiskAnalysis;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Schema(description = "기업 리스크 분석 결과")
public record RiskAnalysisResponse(

        @Schema(description = "기업 ID", example = "1")
        Long companyId,

        @Schema(description = "기업명", example = "네이버")
        String companyName,

        @Schema(description = "종목코드", example = "035420")
        String stockCode,

        @Schema(description = "위험 점수 (0~100)", example = "80")
        int riskScore,

        @Schema(description = "위험 등급 코드", example = "DANGER")
        String riskLevel,

        @Schema(description = "위험 등급 설명", example = "위험")
        String riskLevelDescription,

        @Schema(description = "위험 판단 근거 목록")
        List<String> reasons,

        @Schema(description = "분석 일시")
        LocalDateTime analyzedAt

) {
    public static RiskAnalysisResponse from(RiskAnalysis analysis) {
        List<String> reasonList = (analysis.getReasons() != null && !analysis.getReasons().isBlank())
                ? Arrays.asList(analysis.getReasons().split("; "))
                : List.of("분석 데이터 없음");

        return new RiskAnalysisResponse(
                analysis.getCompany().getId(),
                analysis.getCompany().getCompanyName(),
                analysis.getCompany().getStockCode(),
                analysis.getRiskScore(),
                analysis.getRiskLevel().name(),
                analysis.getRiskLevel().getDescription(),
                reasonList,
                analysis.getAnalyzedAt()
        );
    }
}
