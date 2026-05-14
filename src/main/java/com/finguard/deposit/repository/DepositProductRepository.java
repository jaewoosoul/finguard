package com.finguard.deposit.repository;

import com.finguard.deposit.domain.DepositProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DepositProductRepository extends JpaRepository<DepositProduct, Long> {

    @Query("SELECT d FROM DepositProduct d WHERE " +
            "LOWER(d.financialCompanyName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(d.productName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<DepositProduct> searchByKeyword(@Param("keyword") String keyword);
}
