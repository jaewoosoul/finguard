package com.finguard.common.client;

import com.finguard.common.client.dto.DepositProductData;

import java.util.List;

/**
 * 예금자보호 금융상품 외부 API 클라이언트 인터페이스
 *
 * <p>향후 연동 대상:
 * <ul>
 *   <li>금융감독원 금융상품통합비교공시 API</li>
 *   <li>예금보험공사 공시 데이터</li>
 * </ul>
 * 현재는 Mock 구현체({@link com.finguard.common.client.mock.MockDepositProductApiClient})를 사용합니다.
 */
public interface DepositProductApiClient {

    /**
     * 예금자보호 대상 금융상품 목록을 조회합니다.
     *
     * @return 금융상품 데이터 목록
     */
    List<DepositProductData> fetchDepositProducts();
}
