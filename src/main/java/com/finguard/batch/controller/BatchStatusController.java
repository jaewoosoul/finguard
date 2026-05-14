package com.finguard.batch.controller;

import com.finguard.batch.dto.BatchStatusResponse;
import com.finguard.batch.service.BatchStatusService;
import com.finguard.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Admin", description = "관리자 API (데이터 수집 상태)")
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class BatchStatusController {

    private final BatchStatusService batchStatusService;

    @Operation(
            summary = "배치 데이터 수집 상태 조회",
            description = "주가·공시·예금상품 외부 데이터 수집 배치 작업의 현재 상태를 조회합니다."
    )
    @GetMapping("/batch-status")
    public ApiResponse<BatchStatusResponse> getBatchStatus() {
        return ApiResponse.success(batchStatusService.getBatchStatus());
    }
}
