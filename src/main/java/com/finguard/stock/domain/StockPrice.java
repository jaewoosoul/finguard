package com.finguard.stock.domain;

import com.finguard.company.domain.Company;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_price",
        indexes = @Index(name = "idx_stock_price_company_date", columnList = "company_id, trade_date DESC"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class StockPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false)
    private LocalDate tradeDate;

    // 종가 (원화 기준 정수)
    @Column(nullable = false)
    private Long closePrice;

    // 거래량
    @Column(nullable = false)
    private Long volume;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @Builder
    public StockPrice(Company company, LocalDate tradeDate, Long closePrice, Long volume) {
        this.company = company;
        this.tradeDate = tradeDate;
        this.closePrice = closePrice;
        this.volume = volume;
    }
}
