package com.corebank.controller;

import com.corebank.dto.ApiResponse;
import com.corebank.dto.TransferRequest;
import com.corebank.dto.TransferResponse;
import com.corebank.service.TransferService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/fund-transfers", "/transfer"})
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    @PostMapping({"", "/execute"})
    public ResponseEntity<ApiResponse<TransferResponse>> transferFunds(
            @Valid @RequestBody TransferRequest request,
            Authentication authentication,
            HttpServletRequest httpServletRequest
    ) {
        String userEmail = authentication != null ? authentication.getName() : "anonymous";
        String ipAddress = httpServletRequest.getRemoteAddr();
        TransferResponse response = transferService.transferFunds(request, userEmail, ipAddress);
        return ResponseEntity.ok(ApiResponse.success("Fund transfer completed successfully", response));
    }
}
