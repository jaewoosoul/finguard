package com.finguard.common.client.dto;

import java.time.LocalDate;

/**
 * 외부 공시 API 응답 데이터 (OpenDART API 연동 예정)
 */
public record DisclosureData(
        String stockCode,
        String title,
        LocalDate disclosureDate
) {
}
