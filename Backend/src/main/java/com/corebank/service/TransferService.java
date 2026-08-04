package com.corebank.service;

import com.corebank.dto.TransferRequest;
import com.corebank.dto.TransferResponse;

public interface TransferService {
    TransferResponse transferFunds(TransferRequest request, String currentUserEmail, String ipAddress);
}
