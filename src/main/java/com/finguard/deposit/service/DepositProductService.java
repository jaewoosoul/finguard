package com.finguard.deposit.service;

import com.finguard.deposit.dto.DepositProductResponse;

import java.util.List;

public interface DepositProductService {

    List<DepositProductResponse> searchDepositProducts(String keyword);
}
