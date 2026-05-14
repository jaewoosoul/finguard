package com.finguard.risk.repository;

import com.finguard.company.domain.Company;
import com.finguard.risk.domain.RiskAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RiskAnalysisRepository extends JpaRepository<RiskAnalysis, Long> {

    // 가장 최근 분석 결과 1건 조회
    Optional<RiskAnalysis> findTopByCompanyOrderByAnalyzedAtDesc(Company company);

    List<RiskAnalysis> findByCompanyOrderByAnalyzedAtDesc(Company company);
}
