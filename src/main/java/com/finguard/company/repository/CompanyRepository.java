package com.finguard.company.repository;

import com.finguard.company.domain.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Set;

public interface CompanyRepository extends JpaRepository<Company, Long> {

    List<Company> findByCompanyNameContainingIgnoreCase(String keyword);

    boolean existsByStockCode(String stockCode);

    @Query("SELECT c.stockCode FROM Company c")
    Set<String> findAllStockCodes();
}
