package com.finguard.common.client;

import com.finguard.common.client.dto.DisclosureData;
import com.finguard.common.client.dto.opendart.OpenDartDisclosureItem;
import com.finguard.common.client.dto.opendart.OpenDartListResponse;
import com.finguard.global.config.OpenDartProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

@Slf4j
@Primary
@Component
public class OpenDartDisclosureApiClient implements DisclosureApiClient {

    private static final DateTimeFormatter DART_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final OpenDartProperties properties;
    private final RestClient restClient;
    private final OpenDartCorpCodeLoader corpCodeLoader;

    public OpenDartDisclosureApiClient(
            OpenDartProperties properties,
            @Qualifier("openDartRestClient") RestClient restClient,
            OpenDartCorpCodeLoader corpCodeLoader) {
        this.properties = properties;
        this.restClient = restClient;
        this.corpCodeLoader = corpCodeLoader;
    }

    @Override
    public List<DisclosureData> fetchDisclosures(String stockCode, LocalDate from, LocalDate to) {
        String corpCode = corpCodeLoader.getCorpCode(stockCode);
        if (corpCode == null) {
            log.warn("[OpenDART] 종목코드 {}에 해당하는 corp_code를 찾을 수 없습니다.", stockCode);
            return Collections.emptyList();
        }

        OpenDartListResponse response = restClient.get()
                .uri(uri -> uri.path("/list.json")
                        .queryParam("crtfc_key", properties.apiKey())
                        .queryParam("corp_code", corpCode)
                        .queryParam("bgn_de", from.format(DART_DATE))
                        .queryParam("end_de", to.format(DART_DATE))
                        .queryParam("page_count", 100)
                        .build())
                .retrieve()
                .body(OpenDartListResponse.class);

        if (response == null || !response.isSuccess() || response.list() == null) {
            log.warn("[OpenDART] 공시 목록 조회 실패: stockCode={}, status={}", stockCode,
                    response != null ? response.status() : "null");
            return Collections.emptyList();
        }

        log.info("[OpenDART] 공시 {}건 조회: stockCode={}, from={}, to={}", response.list().size(), stockCode, from, to);
        return response.list().stream()
                .map(item -> toDisclosureData(item, stockCode))
                .toList();
    }

    private DisclosureData toDisclosureData(OpenDartDisclosureItem item, String stockCode) {
        LocalDate date = LocalDate.parse(item.rceptDt(), DART_DATE);
        return new DisclosureData(stockCode, item.reportNm(), date);
    }
}
