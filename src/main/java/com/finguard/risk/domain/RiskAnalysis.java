package com.finguard.risk.domain;

import com.finguard.company.domain.Company;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "risk_analysis",
        indexes = @Index(name = "idx_risk_analysis_company_time", columnList = "company_id, analyzed_at DESC"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RiskAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    // 0~100 사이의 종합 위험 점수
    @Column(nullable = false)
    private int riskScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RiskLevel riskLevel;

    // 위험 판단 근거 (세미콜론 구분)
    @Column(length = 2000)
    private String reasons;

    @Column(nullable = false)
    private LocalDateTime analyzedAt;

    @Builder
    public RiskAnalysis(Company company, int riskScore, RiskLevel riskLevel,
                        String reasons, LocalDateTime analyzedAt) {
        this.company = company;
        this.riskScore = riskScore;
        this.riskLevel = riskLevel;
        this.reasons = reasons;
        this.analyzedAt = analyzedAt;
    }
}
