package com.finguard.batch.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
@Schema(description = "배치 데이터 수집 상태")
public record BatchStatusResponse(

        @Schema(description = "주가 데이터 수집 상태", example = "MOCK")
        String stockDataStatus,

        @Schema(description = "공시 데이터 수집 상태", example = "MOCK")
        String disclosureDataStatus,

        @Schema(description = "예금상품 데이터 수집 상태", example = "MOCK")
        String depositProductDataStatus,

        @Schema(description = "상태 조회 일시")
        LocalDateTime checkedAt,

        @Schema(description = "안내 메시지")
        String message

) {
}
