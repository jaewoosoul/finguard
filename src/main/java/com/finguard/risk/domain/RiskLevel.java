package com.finguard.risk.domain;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RiskLevel {

    STABLE("안정", 0, 39),
    CAUTION("주의", 40, 69),
    DANGER("위험", 70, 100);

    private final String description;
    private final int minScore;
    private final int maxScore;

    public static RiskLevel from(int score) {
        if (score <= 39) return STABLE;
        if (score <= 69) return CAUTION;
        return DANGER;
    }
}
