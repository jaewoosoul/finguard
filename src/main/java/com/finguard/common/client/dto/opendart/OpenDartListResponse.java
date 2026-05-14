package com.finguard.common.client.dto.opendart;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record OpenDartListResponse(
        String status,
        String message,
        @JsonProperty("page_no") int pageNo,
        @JsonProperty("page_count") int pageCount,
        @JsonProperty("total_count") int totalCount,
        @JsonProperty("total_page") int totalPage,
        List<OpenDartDisclosureItem> list
) {
    // OpenDART status "000" = 정상, "010" = 데이터 없음
    public boolean isSuccess() {
        return "000".equals(status) || "010".equals(status);
    }
}
