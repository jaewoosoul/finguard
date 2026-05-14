package com.finguard.risk.service;

import com.finguard.common.client.StockApiClient;
import com.finguard.common.client.dto.StockPriceData;
import com.finguard.company.domain.Company;
import com.finguard.company.repository.CompanyRepository;
import com.finguard.disclosure.domain.Disclosure;
import com.finguard.disclosure.repository.DisclosureRepository;
import com.finguard.global.exception.BusinessException;
import com.finguard.global.exception.ErrorCode;
import com.finguard.risk.domain.RiskAnalysis;
import com.finguard.risk.domain.RiskLevel;
import com.finguard.risk.dto.RiskAnalysisResponse;
import com.finguard.risk.repository.RiskAnalysisRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RiskAnalysisServiceImpl implements RiskAnalysisService {

    // 위험 공시 키워드 목록 (향후 DB 또는 외부 설정으로 관리 가능)
    private static final List<String> RISK_KEYWORDS = List.of(
            "소송", "횡령", "감사의견", "상장폐지", "영업손실",
            "불성실공시", "부도", "파산", "조사", "제재"
    );

    // 키워드 점수 배점 (키워드 1개당 +10점, 최대 40점)
    private static final int KEYWORD_SCORE_PER_ITEM = 10;
    private static final int KEYWORD_SCORE_MAX = 40;

    // 변동성 임계값 (일평균 절대 수익률 %)
    private static final double VOLATILITY_HIGH_THRESHOLD = 6.0;
    private static final double VOLATILITY_MID_THRESHOLD = 3.0;

    // 거래량 급증 임계값 (최근 5일 평균 / 이전 25일 평균)
    private static final double VOLUME_SURGE_THRESHOLD = 2.0;

    private final CompanyRepository companyRepository;
    private final StockApiClient stockApiClient;
    private final DisclosureRepository disclosureRepository;
    private final RiskAnalysisRepository riskAnalysisRepository;

    @Override
    @Transactional
    public RiskAnalysisResponse analyzeAndGetRisk(Long companyId) {
        Company company = findCompany(companyId);

        // 당일 분석 결과가 있으면 재사용 (중복 계산 방지)
        Optional<RiskAnalysis> cached = riskAnalysisRepository
                .findTopByCompanyOrderByAnalyzedAtDesc(company);
        if (cached.isPresent() && isToday(cached.get().getAnalyzedAt())) {
            log.info("캐시된 리스크 분석 결과 반환: companyId={}", companyId);
            return RiskAnalysisResponse.from(cached.get());
        }

        return performAnalysis(company);
    }

    @Override
    @Transactional
    public RiskAnalysisResponse forceAnalyze(Long companyId) {
        Company company = findCompany(companyId);
        return performAnalysis(company);
    }

    private RiskAnalysisResponse performAnalysis(Company company) {
        log.info("리스크 분석 시작: companyId={}, companyName={}", company.getId(), company.getCompanyName());

        int totalScore = 0;
        List<String> reasons = new ArrayList<>();

        // ── Rule 1: 거래량 급증 탐지 ──────────────────────────────────────────
        List<StockPriceData> prices = stockApiClient.fetchStockPrices(
                company.getStockCode(),
                LocalDate.now().minusDays(30),
                LocalDate.now()
        );
        int volumeScore = evaluateVolumeSurge(prices, reasons);
        totalScore += volumeScore;

        // ── Rule 2: 주가 변동성 탐지 ─────────────────────────────────────────
        int volatilityScore = evaluateVolatility(prices, reasons);
        totalScore += volatilityScore;

        // ── Rule 3: 위험 공시 키워드 탐지 ────────────────────────────────────
        List<Disclosure> recentDisclosures = disclosureRepository
                .findByCompanyAndDisclosureDateAfterOrderByDisclosureDateDesc(
                        company, LocalDate.now().minusDays(90));
        int keywordScore = evaluateDisclosureKeywords(recentDisclosures, reasons);
        totalScore += keywordScore;

        // 최종 점수 0~100 범위 고정
        int finalScore = Math.min(100, Math.max(0, totalScore));
        RiskLevel riskLevel = RiskLevel.from(finalScore);

        if (reasons.isEmpty()) {
            reasons.add("특이 위험 신호 없음 (안정 상태)");
        }

        RiskAnalysis analysis = RiskAnalysis.builder()
                .company(company)
                .riskScore(finalScore)
                .riskLevel(riskLevel)
                .reasons(String.join("; ", reasons))
                .analyzedAt(LocalDateTime.now())
                .build();

        riskAnalysisRepository.save(analysis);
        log.info("리스크 분석 완료: companyId={}, score={}, level={}", company.getId(), finalScore, riskLevel);

        return RiskAnalysisResponse.from(analysis);
    }

    /**
     * Rule 1: 최근 5일 평균 거래량이 이전 25일 평균 대비 2배 이상이면 위험 신호
     * 배경: 비정상적 거래량 증가는 내부자 거래, 작전 세력, 호재/악재 유출 가능성을 내포
     */
    private int evaluateVolumeSurge(List<StockPriceData> prices, List<String> reasons) {
        if (prices.size() < 10) return 0;

        // Yahoo Finance는 오래된 날짜 순이므로 뒤쪽이 최근
        int size = prices.size();
        double recentAvg = prices.subList(size - 5, size).stream()
                .mapToLong(StockPriceData::volume)
                .average().orElse(0);

        double prevAvg = prices.subList(0, size - 5).stream()
                .mapToLong(StockPriceData::volume)
                .average().orElse(0);

        if (prevAvg > 0 && (recentAvg / prevAvg) >= VOLUME_SURGE_THRESHOLD) {
            double ratio = recentAvg / prevAvg;
            reasons.add(String.format("거래량 이상 급증 감지 (최근 5일 평균 거래량이 이전 대비 %.1f배)", ratio));
            return 20;
        }
        return 0;
    }

    /**
     * Rule 2: 일평균 절대 수익률(변동성)이 임계값을 초과하면 위험 신호
     * 배경: 주가 급등락은 기업 불확실성 확대, 투자 심리 불안을 반영
     */
    private int evaluateVolatility(List<StockPriceData> prices, List<String> reasons) {
        if (prices.size() < 2) return 0;

        double avgDailyChange = calculateAvgAbsDailyReturn(prices);

        if (avgDailyChange > VOLATILITY_HIGH_THRESHOLD) {
            reasons.add(String.format("주가 변동성 매우 높음 (일평균 변동률 %.1f%% — 기준: %.0f%% 초과)",
                    avgDailyChange, VOLATILITY_HIGH_THRESHOLD));
            return 30;
        } else if (avgDailyChange > VOLATILITY_MID_THRESHOLD) {
            reasons.add(String.format("주가 변동성 증가 (일평균 변동률 %.1f%% — 기준: %.0f%% 초과)",
                    avgDailyChange, VOLATILITY_MID_THRESHOLD));
            return 15;
        }
        return 0;
    }

    /**
     * Rule 3: 최근 90일 공시 제목에 위험 키워드가 포함된 경우 위험 신호
     * 배경: 소송·횡령·감사의견·영업손실 등 공시는 재무 건전성 악화의 선행 지표
     */
    private int evaluateDisclosureKeywords(List<Disclosure> disclosures, List<String> reasons) {
        int score = 0;
        for (Disclosure disclosure : disclosures) {
            if (score >= KEYWORD_SCORE_MAX) break;

            for (String keyword : RISK_KEYWORDS) {
                if (disclosure.getTitle().contains(keyword)) {
                    score = Math.min(score + KEYWORD_SCORE_PER_ITEM, KEYWORD_SCORE_MAX);
                    reasons.add(String.format("위험 공시 감지 [%s]: \"%s\" (%s)",
                            keyword, disclosure.getTitle(), disclosure.getDisclosureDate()));
                    disclosure.markRiskDetected();
                    break; // 공시 1건당 키워드 1개만 카운트
                }
            }
        }
        return score;
    }

    private double calculateAvgAbsDailyReturn(List<StockPriceData> prices) {
        List<Double> dailyReturns = new ArrayList<>();
        for (int i = 1; i < prices.size(); i++) {
            double today = prices.get(i).closePrice().doubleValue();
            double yesterday = prices.get(i - 1).closePrice().doubleValue();
            if (yesterday > 0) {
                dailyReturns.add(Math.abs((today - yesterday) / yesterday) * 100.0);
            }
        }
        return dailyReturns.stream().mapToDouble(d -> d).average().orElse(0.0);
    }

    private Company findCompany(Long companyId) {
        return companyRepository.findById(companyId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COMPANY_NOT_FOUND));
    }

    private boolean isToday(LocalDateTime dateTime) {
        return dateTime.toLocalDate().equals(LocalDate.now());
    }
}
