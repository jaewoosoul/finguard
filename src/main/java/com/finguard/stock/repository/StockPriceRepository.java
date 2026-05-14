package com.finguard.stock.repository;

import com.finguard.company.domain.Company;
import com.finguard.stock.domain.StockPrice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockPriceRepository extends JpaRepository<StockPrice, Long> {

    // 최근 N개 주가 데이터 조회 (날짜 내림차순)
    List<StockPrice> findTop30ByCompanyOrderByTradeDateDesc(Company company);

    List<StockPrice> findByCompanyOrderByTradeDateDesc(Company company);
}
