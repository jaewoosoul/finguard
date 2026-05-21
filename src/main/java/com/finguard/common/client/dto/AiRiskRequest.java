package com.finguard.common.client.dto;

import java.time.LocalDate;
import java.util.List;

public record AiRiskRequest(
        String stockCode,
        List<StockPriceItem> stockPrices,
        List<DisclosureItem> disclosures
) {
    public record StockPriceItem(LocalDate date, long closePrice, long volume) {}
    public record DisclosureItem(String title, LocalDate disclosureDate) {}
}
