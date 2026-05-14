package com.finguard.common.client;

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
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipInputStream;

@Slf4j
@Component
public class OpenDartCorpCodeLoader {

    private final RestClient restClient;
    private final OpenDartProperties properties;

    private Map<String, String> stockToCorpCode = new HashMap<>();

    public OpenDartCorpCodeLoader(
            @Qualifier("openDartRestClient") RestClient restClient,
            OpenDartProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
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
            stockToCorpCode = parseCorpCodeXml(xmlBytes);
            log.info("[OpenDART] 기업 코드 {}건 로딩 완료", stockToCorpCode.size());

        } catch (Exception e) {
            log.error("[OpenDART] 기업 코드 로딩 실패: {}", e.getMessage(), e);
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

    private Map<String, String> parseCorpCodeXml(byte[] xmlBytes) throws Exception {
        Document doc = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(new ByteArrayInputStream(xmlBytes));

        NodeList lists = doc.getElementsByTagName("list");
        Map<String, String> map = new HashMap<>(lists.getLength());

        for (int i = 0; i < lists.getLength(); i++) {
            var node = lists.item(i);
            String corpCode = null, stockCode = null;
            var children = node.getChildNodes();
            for (int j = 0; j < children.getLength(); j++) {
                var child = children.item(j);
                if ("corp_code".equals(child.getNodeName())) corpCode = child.getTextContent().trim();
                if ("stock_code".equals(child.getNodeName())) stockCode = child.getTextContent().trim();
            }
            if (corpCode != null && stockCode != null && !stockCode.isEmpty()) {
                map.put(stockCode, corpCode);
            }
        }
        return map;
    }
}
