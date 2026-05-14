package com.finguard.disclosure.domain;

import com.finguard.company.domain.Company;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "disclosure",
        indexes = @Index(name = "idx_disclosure_company_date", columnList = "company_id, disclosure_date DESC"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class Disclosure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private LocalDate disclosureDate;

    // 위험 키워드 감지 여부 (소송, 횡령, 감사의견, 상장폐지, 영업손실, 불성실공시 등)
    @Column(nullable = false)
    private boolean riskKeywordDetected = false;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @Builder
    public Disclosure(Company company, String title, LocalDate disclosureDate) {
        this.company = company;
        this.title = title;
        this.disclosureDate = disclosureDate;
    }

    public void markRiskDetected() {
        this.riskKeywordDetected = true;
    }
}
