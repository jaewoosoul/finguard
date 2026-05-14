package com.finguard.common.client.dto.opendart;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenDartCompanyResponse(
        String status,
        String message,
        @JsonProperty("corp_code") String corpCode,
        @JsonProperty("corp_name") String corpName,
        @JsonProperty("stock_code") String stockCode
) {
    public boolean isSuccess() {
        return "000".equals(status);
    }
}
