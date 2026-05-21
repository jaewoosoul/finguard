package com.finguard.company.controller;

import com.finguard.common.dto.ApiResponse;
import com.finguard.company.dto.CompanyResponse;
import com.finguard.company.service.CompanyService;
import com.finguard.risk.dto.RiskAnalysisResponse;
import com.finguard.risk.service.RiskAnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Company", description = "기업 정보 및 리스크 분석 API")
@RestController
@RequestMapping("/api/companies")
@RequiredArgsConstructor
public class CompanyController {

    private final CompanyService companyService;
    private final RiskAnalysisService riskAnalysisService;

    @Operation(
            summary = "기업 검색",
            description = "기업명 키워드로 기업을 검색합니다. keyword 미입력 시 전체 목록을 반환합니다."
    )
    @GetMapping
    public ApiResponse<List<CompanyResponse>> searchCompanies(
            @Parameter(description = "검색 키워드 (기업명)", example = "삼성")
            @RequestParam(required = false) String keyword) {
        return ApiResponse.success(companyService.searchCompanies(keyword));
    }

    @Operation(summary = "기업 상세 조회", description = "기업 ID로 기업 상세 정보를 조회합니다.")
    @GetMapping("/{companyId}")
    public ApiResponse<CompanyResponse> getCompany(
            @Parameter(description = "기업 ID", example = "1")
            @PathVariable Long companyId) {
        return ApiResponse.success(companyService.getCompany(companyId));
    }

    @Operation(
            summary = "기업 리스크 분석 결과 조회",
            description = """
                    당일 분석 결과가 있으면 캐시된 결과를 반환하고,
                    없으면 룰 기반 분석을 수행 후 저장하여 반환합니다.

                    **분석 기준:**
                    - 거래량 급증: 최근 5일 평균 거래량이 이전 대비 2배 이상 → +20점
                    - 변동성 증가: 일평균 변동률 3~6% → +15점, 6% 초과 → +30점
                    - 위험 공시 키워드: 소송·횡령·감사의견·상장폐지·영업손실·불성실공시 등 → 건당 +10점 (최대 +40점)
                    """
    )
    @GetMapping("/{companyId}/risk")
    public ApiResponse<RiskAnalysisResponse> getRiskAnalysis(
            @Parameter(description = "기업 ID", example = "1")
            @PathVariable Long companyId) {
        return ApiResponse.success(riskAnalysisService.analyzeAndGetRisk(companyId));
    }

    @Operation(
            summary = "기업 리스크 강제 재분석",
            description = "당일 캐시된 결과를 무시하고 즉시 새로 분석합니다. AI 서버가 실행 중이면 AI 점수도 반영됩니다."
    )
    @PostMapping("/{companyId}/risk/analyze")
    public ApiResponse<RiskAnalysisResponse> forceAnalyze(
            @Parameter(description = "기업 ID", example = "1")
            @PathVariable Long companyId) {
        return ApiResponse.success(riskAnalysisService.forceAnalyze(companyId));
    }
}
