package com.finguard.common.client;

import com.finguard.common.client.dto.AiRiskRequest;
import com.finguard.common.client.dto.AiRiskResponse;

public interface AiRiskApiClient {
    AiRiskResponse analyze(AiRiskRequest request);
}
