package com.finguard.company.service;

import com.finguard.company.dto.CompanyResponse;

import java.util.List;

public interface CompanyService {

    List<CompanyResponse> searchCompanies(String keyword);

    CompanyResponse getCompany(Long companyId);
}
