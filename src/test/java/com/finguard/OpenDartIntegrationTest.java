package com.finguard;

import com.finguard.common.client.OpenDartCorpCodeLoader;
import com.finguard.common.client.OpenDartDisclosureApiClient;
import com.finguard.common.client.dto.DisclosureData;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@TestPropertySource(properties = {
        "external.opendart.api-key=795eed2e3fe6a47c42ee1d462923dc26ea739ae6"
})
class OpenDartIntegrationTest {

    @Autowired
    OpenDartCorpCodeLoader corpCodeLoader;

    @Autowired
    OpenDartDisclosureApiClient client;

    @Test
    void 종목코드로_corp_code_조회() {
        String corpCode = corpCodeLoader.getCorpCode("005930");
        System.out.println("삼성전자 corp_code: " + corpCode);
        assertThat(corpCode).isEqualTo("00126380");
    }

    @Test
    void 삼성전자_공시_조회() {
        List<DisclosureData> disclosures = client.fetchDisclosures(
                "005930",
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 5, 11)
        );

        System.out.println("삼성전자 공시 건수: " + disclosures.size());
        disclosures.stream().limit(5).forEach(d ->
                System.out.printf("  [%s] %s%n", d.disclosureDate(), d.title())
        );

        assertThat(disclosures).isNotEmpty();
    }

    @Test
    void 존재하지_않는_종목코드_조회() {
        List<DisclosureData> result = client.fetchDisclosures(
                "999999",
                LocalDate.now().minusMonths(1),
                LocalDate.now()
        );
        assertThat(result).isEmpty();
    }
}
