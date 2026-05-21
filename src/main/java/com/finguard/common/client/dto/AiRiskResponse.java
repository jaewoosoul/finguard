package com.finguard.common.client.dto;

import java.util.List;

public record AiRiskResponse(int aiScore, List<String> reasons) {}
