package com.corebank.controller;

import com.corebank.dto.AddBeneficiaryRequest;
import com.corebank.dto.ApiResponse;
import com.corebank.dto.BeneficiaryDto;
import com.corebank.service.BeneficiaryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryController {

    private final BeneficiaryService beneficiaryService;

    @PostMapping({"", "/register"})
    public ResponseEntity<ApiResponse<BeneficiaryDto>> addBeneficiary(
            @Valid @RequestBody AddBeneficiaryRequest request,
            Authentication authentication
    ) {
        BeneficiaryDto beneficiary = beneficiaryService.addBeneficiary(request, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Beneficiary added successfully", beneficiary));
    }

    @GetMapping({"", "/my"})
    public ResponseEntity<ApiResponse<List<BeneficiaryDto>>> getMyBeneficiaries(Authentication authentication) {
        List<BeneficiaryDto> beneficiaries = beneficiaryService.getMyBeneficiaries(authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Beneficiaries retrieved successfully", beneficiaries));
    }

    @DeleteMapping({"/{id}", "/{id}/remove"})
    public ResponseEntity<ApiResponse<Void>> deleteBeneficiary(@PathVariable Long id, Authentication authentication) {
        beneficiaryService.deleteBeneficiary(id, authentication.getName());
        return ResponseEntity.ok(ApiResponse.success("Beneficiary deleted successfully"));
    }
}
