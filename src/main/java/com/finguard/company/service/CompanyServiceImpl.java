package com.finguard.company.service;

import com.finguard.company.domain.Company;
import com.finguard.company.dto.CompanyResponse;
import com.finguard.company.repository.CompanyRepository;
import com.finguard.global.exception.BusinessException;
import com.finguard.global.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CompanyServiceImpl implements CompanyService {

    private final CompanyRepository companyRepository;

    @Override
    public List<CompanyResponse> searchCompanies(String keyword) {
        List<Company> companies = (keyword == null || keyword.isBlank())
                ? companyRepository.findAll()
                : companyRepository.findByCompanyNameContainingIgnoreCase(keyword);

        return companies.stream()
                .map(CompanyResponse::from)
                .toList();
    }

    @Override
    public CompanyResponse getCompany(Long companyId) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COMPANY_NOT_FOUND));
        return CompanyResponse.from(company);
    }
}
