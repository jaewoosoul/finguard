package com.finguard.common.client;

import com.finguard.common.client.dto.DisclosureData;

import java.time.LocalDate;
import java.util.List;

/**
 * 공시 데이터 외부 API 클라이언트 인터페이스
 *
 * <p>향후 연동 대상:
 * <ul>
 *   <li>금융감독원 OpenDART API (https://opendart.fss.or.kr)</li>
 * </ul>
 * 현재는 Mock 구현체({@link com.finguard.common.client.mock.MockDisclosureApiClient})를 사용합니다.
 */
public interface DisclosureApiClient {

    /**
     * 특정 종목의 기간별 공시 목록을 조회합니다.
     *
     * @param stockCode 종목코드
     * @param from      조회 시작일
     * @param to        조회 종료일
     * @return 공시 데이터 목록
     */
    List<DisclosureData> fetchDisclosures(String stockCode, LocalDate from, LocalDate to);
}
