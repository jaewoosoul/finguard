package com.finguard.global.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // Company
    COMPANY_NOT_FOUND("C001", "해당 기업을 찾을 수 없습니다."),

    // Risk
    RISK_ANALYSIS_FAILED("R001", "리스크 분석 중 오류가 발생했습니다."),
    INSUFFICIENT_DATA("R002", "분석에 필요한 데이터가 부족합니다."),

    // Deposit
    DEPOSIT_PRODUCT_NOT_FOUND("D001", "해당 금융상품을 찾을 수 없습니다."),

    // Common
    INVALID_INPUT("G001", "입력값이 올바르지 않습니다."),
    INTERNAL_SERVER_ERROR("G002", "서버 내부 오류가 발생했습니다.");

    private final String code;
    private final String message;
}
