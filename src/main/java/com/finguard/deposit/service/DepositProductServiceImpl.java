package com.finguard.deposit.service;

import com.finguard.deposit.domain.DepositProduct;
import com.finguard.deposit.dto.DepositProductResponse;
import com.finguard.deposit.repository.DepositProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DepositProductServiceImpl implements DepositProductService {

    private final DepositProductRepository depositProductRepository;

    @Override
    public List<DepositProductResponse> searchDepositProducts(String keyword) {
        List<DepositProduct> products = (keyword == null || keyword.isBlank())
                ? depositProductRepository.findAll()
                : depositProductRepository.searchByKeyword(keyword);

        return products.stream()
                .map(DepositProductResponse::from)
                .toList();
    }
}
