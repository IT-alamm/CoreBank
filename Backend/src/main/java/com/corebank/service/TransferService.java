package com.corebank.service;

import com.corebank.dto.TransferRequest;
import com.corebank.dto.TransferResponse;

public interface TransferService {
    TransferResponse transferFunds(TransferRequest request, String currentUserEmail, String ipAddress);

    /**
     * Staff transfer: ADMIN/MANAGER moves money from ANY account to ANY account.
     * Skips ownership and beneficiary checks; balance/active checks still apply.
     */
    TransferResponse adminTransfer(TransferRequest request, String adminEmail, String ipAddress);
}
