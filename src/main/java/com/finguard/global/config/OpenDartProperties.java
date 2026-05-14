package com.finguard.global.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "external.opendart")
public record OpenDartProperties(
        String apiKey,
        String baseUrl
) {}
