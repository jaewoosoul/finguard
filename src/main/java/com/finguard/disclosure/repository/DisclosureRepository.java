package com.finguard.disclosure.repository;

import com.finguard.company.domain.Company;
import com.finguard.disclosure.domain.Disclosure;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface DisclosureRepository extends JpaRepository<Disclosure, Long> {

    // 특정 기업의 날짜 이후 공시 목록 조회
    List<Disclosure> findByCompanyAndDisclosureDateAfterOrderByDisclosureDateDesc(
            Company company, LocalDate date);

    List<Disclosure> findByCompanyOrderByDisclosureDateDesc(Company company);
}
