package com.finguard.global.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class OpenDartRestClientConfig {

    @Bean("openDartRestClient")
    public RestClient openDartRestClient(OpenDartProperties properties) {
        return RestClient.builder()
                .baseUrl(properties.baseUrl())
                .build();
    }
}
