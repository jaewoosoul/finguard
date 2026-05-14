package com.finguard.batch.service;

import com.finguard.batch.dto.BatchStatusResponse;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class BatchStatusService {

    public BatchStatusResponse getBatchStatus() {
        // TODO: 실제 배치 작업 도입 시 Spring Batch JobRepository 또는 별도 상태 테이블과 연동
        return BatchStatusResponse.builder()
                .stockDataStatus("MOCK")
                .disclosureDataStatus("MOCK")
                .depositProductDataStatus("MOCK")
                .checkedAt(LocalDateTime.now())
                .message("현재 Mock 데이터를 사용합니다. 향후 OpenDART·KRX API 배치 연동 예정입니다.")
                .build();
    }
}
