package com.finguard.disclosure.service;

import com.finguard.common.client.DisclosureApiClient;
import com.finguard.common.client.dto.DisclosureData;
import com.finguard.company.domain.Company;
import com.finguard.company.repository.CompanyRepository;
import com.finguard.disclosure.domain.Disclosure;
import com.finguard.disclosure.repository.DisclosureRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DisclosureSyncService {

    private static final int SYNC_DAYS = 90;

    private final CompanyRepository companyRepository;
    private final DisclosureRepository disclosureRepository;
    private final DisclosureApiClient disclosureApiClient;

    @Transactional
    public void syncAll() {
        List<Company> companies = companyRepository.findAll();
        log.info("[공시 동기화] 전체 기업 {}개 동기화 시작", companies.size());

        int total = 0;
        for (Company company : companies) {
            total += syncCompany(company);
        }

        log.info("[공시 동기화] 완료 — 신규 저장 {}건", total);
    }

    @Transactional
    public int syncCompany(Company company) {
        LocalDate from = LocalDate.now().minusDays(SYNC_DAYS);
        LocalDate to = LocalDate.now();

        List<DisclosureData> fetched = disclosureApiClient.fetchDisclosures(company.getStockCode(), from, to);
        if (fetched.isEmpty()) return 0;

        // 중복 저장 방지: 이미 DB에 있는 제목+날짜 조합은 건너뜀
        Set<String> existing = disclosureRepository
                .findByCompanyOrderByDisclosureDateDesc(company)
                .stream()
                .map(d -> d.getTitle() + "_" + d.getDisclosureDate())
                .collect(Collectors.toSet());

        List<Disclosure> toSave = fetched.stream()
                .filter(d -> !existing.contains(d.title() + "_" + d.disclosureDate()))
                .map(d -> Disclosure.builder()
                        .company(company)
                        .title(d.title())
                        .disclosureDate(d.disclosureDate())
                        .build())
                .toList();

        disclosureRepository.saveAll(toSave);
        log.info("[공시 동기화] {} — 신규 {}건 저장 (전체 조회 {}건)", company.getCompanyName(), toSave.size(), fetched.size());
        return toSave.size();
    }
}
