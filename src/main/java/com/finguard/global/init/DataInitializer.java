package com.finguard.global.init;

import com.finguard.company.domain.Company;
import com.finguard.company.repository.CompanyRepository;
import com.finguard.deposit.domain.DepositProduct;
import com.finguard.deposit.repository.DepositProductRepository;
import com.finguard.disclosure.domain.Disclosure;
import com.finguard.disclosure.repository.DisclosureRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * 애플리케이션 시작 시 테스트용 더미 데이터를 초기화합니다.
 *
 * <p>데이터 설계 의도:
 * <ul>
 *   <li>삼성전자: 안정적 주가 + 일반 공시 → STABLE (낮은 점수)</li>
 *   <li>카카오: 중간 변동성 + 거래량 급증 + 영업손실 공시 → CAUTION (중간 점수)</li>
 *   <li>네이버: 고변동성 + 거래량 급증 + 소송·불성실공시 → DANGER (높은 점수)</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final CompanyRepository companyRepository;
    private final DisclosureRepository disclosureRepository;
    private final DepositProductRepository depositProductRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (companyRepository.count() > 0) {
            log.info("[DataInitializer] 데이터가 이미 존재합니다. 초기화를 건너뜁니다.");
            return;
        }

        log.info("[DataInitializer] 테스트 데이터 초기화를 시작합니다.");

        initSamsung();
        initKakao();
        initNaver();
        initDepositProducts();

        log.info("[DataInitializer] 테스트 데이터 초기화 완료.");
    }

    // ── 삼성전자 ─────────────────────────────────────────────────────────────
    // 목표 리스크 점수: ~0점 (STABLE)
    // 주가: 약 75,000원 ±1% 이내 안정적, 거래량 변화 없음
    private void initSamsung() {
        Company samsung = companyRepository.save(
                Company.builder()
                        .companyName("삼성전자")
                        .stockCode("005930")
                        .market("KOSPI")
                        .build());

        disclosureRepository.save(Disclosure.builder()
                .company(samsung)
                .title("삼성전자 2023년 4분기 및 연간 실적 공시")
                .disclosureDate(LocalDate.now().minusDays(20))
                .build());
        disclosureRepository.save(Disclosure.builder()
                .company(samsung)
                .title("삼성전자 자사주 매입 계획 공시")
                .disclosureDate(LocalDate.now().minusDays(45))
                .build());
    }

    private void initKakao() {
        Company kakao = companyRepository.save(
                Company.builder()
                        .companyName("카카오")
                        .stockCode("035720")
                        .market("KOSPI")
                        .build());

        disclosureRepository.save(Disclosure.builder()
                .company(kakao)
                .title("카카오 2023년 4분기 영업손실 관련 공시")
                .disclosureDate(LocalDate.now().minusDays(15))
                .build());
        disclosureRepository.save(Disclosure.builder()
                .company(kakao)
                .title("카카오 계열사 사업 재편 및 구조조정 계획 공시")
                .disclosureDate(LocalDate.now().minusDays(30))
                .build());
    }

    private void initNaver() {
        Company naver = companyRepository.save(
                Company.builder()
                        .companyName("네이버")
                        .stockCode("035420")
                        .market("KOSPI")
                        .build());

        disclosureRepository.save(Disclosure.builder()
                .company(naver)
                .title("네이버 공정거래 관련 대규모 소송 제기 공시")
                .disclosureDate(LocalDate.now().minusDays(10))
                .build());
        disclosureRepository.save(Disclosure.builder()
                .company(naver)
                .title("네이버 자회사 불성실공시법인 지정 예고")
                .disclosureDate(LocalDate.now().minusDays(25))
                .build());
        disclosureRepository.save(Disclosure.builder()
                .company(naver)
                .title("네이버파이낸셜 감사의견 한정 공시")
                .disclosureDate(LocalDate.now().minusDays(40))
                .build());
    }

    // ── 예금자보호 금융상품 ───────────────────────────────────────────────────
    private void initDepositProducts() {
        String[] companies = {
                "KB국민은행", "신한은행", "하나은행", "우리은행", "NH농협은행",
                "카카오뱅크", "토스뱅크", "케이뱅크",
                "미래에셋증권", "삼성생명"
        };
        String[] products = {
                "KB 스타 정기예금", "신한 쏠편한 정기예금", "하나 원큐 정기예금",
                "우리 WON 정기예금", "NH 왈츠 회전예금",
                "카카오뱅크 정기예금", "토스뱅크 파킹통장", "케이뱅크 코드K 정기예금",
                "미래에셋 CMA-RP", "삼성생명 변액저축보험"
        };
        boolean[] protectedFlags = {
                true, true, true, true, true,
                true, true, true,
                false,  // 증권사 CMA는 유형에 따라 다르나 예시로 비보호 처리
                false   // 변액보험은 예금자보호 제외 상품
        };

        for (int i = 0; i < companies.length; i++) {
            depositProductRepository.save(
                    DepositProduct.builder()
                            .financialCompanyName(companies[i])
                            .productName(products[i])
                            .isProtected(protectedFlags[i])
                            .build());
        }
    }


}
