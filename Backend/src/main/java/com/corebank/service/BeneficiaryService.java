package com.corebank.service;

import com.corebank.dto.AddBeneficiaryRequest;
import com.corebank.dto.BeneficiaryDto;

import java.util.List;

public interface BeneficiaryService {
    BeneficiaryDto addBeneficiary(AddBeneficiaryRequest request, String currentUserEmail);
    List<BeneficiaryDto> getMyBeneficiaries(String currentUserEmail);
    void deleteBeneficiary(Long beneficiaryId, String currentUserEmail);
    boolean isBeneficiaryRegistered(String currentUserEmail, String beneficiaryAccount);
}
