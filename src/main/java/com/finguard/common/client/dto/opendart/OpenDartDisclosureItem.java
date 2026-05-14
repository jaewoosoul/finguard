package com.finguard.common.client.dto.opendart;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OpenDartDisclosureItem(
        @JsonProperty("corp_cls") String corpCls,
        @JsonProperty("corp_name") String corpName,
        @JsonProperty("corp_code") String corpCode,
        @JsonProperty("stock_code") String stockCode,
        @JsonProperty("report_nm") String reportNm,
        @JsonProperty("rcept_no") String rceptNo,
        @JsonProperty("flr_nm") String flrNm,
        @JsonProperty("rcept_dt") String rceptDt,
        @JsonProperty("rm") String rm
) {}
