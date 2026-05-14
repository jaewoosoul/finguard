package com.finguard.deposit.domain;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "deposit_product")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class DepositProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String financialCompanyName;

    @Column(nullable = false)
    private String productName;

    // 예금자보호 여부 (예금자보호법 적용 대상: 1인당 최대 5,000만원)
    @Column(nullable = false)
    private boolean isProtected;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @Builder
    public DepositProduct(String financialCompanyName, String productName, boolean isProtected) {
        this.financialCompanyName = financialCompanyName;
        this.productName = productName;
        this.isProtected = isProtected;
    }
}
