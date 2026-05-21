package com.finguard.common.client;

import com.finguard.company.domain.Company;
import com.finguard.company.repository.CompanyRepository;
import com.finguard.global.config.OpenDartProperties;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipInputStream;

@Slf4j
@Component
public class OpenDartCorpCodeLoader {

    private final RestClient restClient;
    private final OpenDartProperties properties;
    private final CompanyRepository companyRepository;

    private Map<String, String> stockToCorpCode = new HashMap<>();
    private Map<String, String> stockToCorpName = new HashMap<>();

    public OpenDartCorpCodeLoader(
            @Qualifier("openDartRestClient") RestClient restClient,
            OpenDartProperties properties,
            CompanyRepository companyRepository) {
        this.restClient = restClient;
        this.properties = properties;
        this.companyRepository = companyRepository;
    }

    @PostConstruct
    public void load() {
        log.info("[OpenDART] 기업 코드 목록 로딩 시작...");
        try {
            byte[] zipBytes = restClient.get()
                    .uri(uri -> uri.path("/corpCode.xml")
                            .queryParam("crtfc_key", properties.apiKey())
                            .build())
                    .retrieve()
                    .body(byte[].class);

            if (zipBytes == null) {
                log.error("[OpenDART] 기업 코드 zip 다운로드 실패");
                return;
            }

            byte[] xmlBytes = extractFirstEntry(zipBytes);
            parseCorpCodeXml(xmlBytes);
            log.info("[OpenDART] 기업 코드 {}건 로딩 완료", stockToCorpCode.size());

            syncCompaniesToDb();

        } catch (Exception e) {
            log.error("[OpenDART] 기업 코드 로딩 실패: {}", e.getMessage(), e);
        }
    }

    private void syncCompaniesToDb() {
        Set<String> existing = companyRepository.findAllStockCodes();

        List<Company> toSave = new ArrayList<>();
        for (Map.Entry<String, String> entry : stockToCorpName.entrySet()) {
            if (!existing.contains(entry.getKey())) {
                toSave.add(Company.builder()
                        .stockCode(entry.getKey())
                        .companyName(entry.getValue())
                        .market("KRX")
                        .build());
            }
        }

        if (!toSave.isEmpty()) {
            companyRepository.saveAll(toSave);
            log.info("[OpenDART] 기업 {}건 DB 저장 완료", toSave.size());
        } else {
            log.info("[OpenDART] 신규 기업 없음, DB 동기화 생략");
        }
    }

    public String getCorpCode(String stockCode) {
        return stockToCorpCode.get(stockCode);
    }

    private byte[] extractFirstEntry(byte[] zipBytes) throws Exception {
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            zis.getNextEntry();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            zis.transferTo(out);
            return out.toByteArray();
        }
    }

    private void parseCorpCodeXml(byte[] xmlBytes) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(new ByteArrayInputStream(xmlBytes));

        NodeList lists = doc.getElementsByTagName("list");
        Map<String, String> codeMap = new HashMap<>(lists.getLength());
        Map<String, String> nameMap = new HashMap<>(lists.getLength());

        for (int i = 0; i < lists.getLength(); i++) {
            var node = lists.item(i);
            String corpCode = null, stockCode = null, corpName = null;
            var children = node.getChildNodes();
            for (int j = 0; j < children.getLength(); j++) {
                var child = children.item(j);
                switch (child.getNodeName()) {
                    case "corp_code" -> corpCode = child.getTextContent().trim();
                    case "stock_code" -> stockCode = child.getTextContent().trim();
                    case "corp_name" -> corpName = child.getTextContent().trim();
                }
            }
            if (corpCode != null && stockCode != null && !stockCode.isEmpty()) {
                codeMap.put(stockCode, corpCode);
                if (corpName != null) nameMap.put(stockCode, corpName);
            }
        }

        this.stockToCorpCode = codeMap;
        this.stockToCorpName = nameMap;
    }
}
