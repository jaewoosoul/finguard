package com.finguard.company.repository;

import com.finguard.company.domain.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    List<Company> findByCompanyNameContainingIgnoreCase(String keyword);

    boolean existsByStockCode(String stockCode);
}
