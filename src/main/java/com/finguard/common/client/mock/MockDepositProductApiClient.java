package com.finguard.common.client.mock;

import com.finguard.common.client.DepositProductApiClient;
import com.finguard.common.client.dto.DepositProductData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * 예금상품 API Mock 구현체
 *
 * TODO: 금융감독원 금융상품통합비교공시 API 실제 구현체로 교체 예정
 * - API 문서: https://finlife.fss.or.kr
 */
@Slf4j
@Component
public class MockDepositProductApiClient implements DepositProductApiClient {

    @Override
    public List<DepositProductData> fetchDepositProducts() {
        log.info("[Mock] DepositProductApiClient - 예금상품 데이터 요청");
        // TODO: 금융감독원 API 연동
        return Collections.emptyList();
    }
}
