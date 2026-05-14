package com.finguard.risk.service;

import com.finguard.risk.dto.RiskAnalysisResponse;

public interface RiskAnalysisService {

    /**
     * 기업 리스크를 분석하고 결과를 저장합니다.
     * 당일 분석 결과가 이미 존재하면 재사용합니다.
     */
    RiskAnalysisResponse analyzeAndGetRisk(Long companyId);

    /**
     * 저장된 최신 리스크 분석 결과를 강제로 새로 계산합니다.
     */
    RiskAnalysisResponse forceAnalyze(Long companyId);
}
