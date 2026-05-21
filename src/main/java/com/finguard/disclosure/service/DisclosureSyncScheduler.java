package com.finguard.disclosure.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DisclosureSyncScheduler {

    private final DisclosureSyncService disclosureSyncService;

    // 매일 오전 8시 실행 (장 시작 전)
    @Scheduled(cron = "0 0 8 * * *")
    public void scheduledSync() {
        log.info("[공시 스케줄러] 정기 동기화 시작");
        disclosureSyncService.syncAll();
    }
}
