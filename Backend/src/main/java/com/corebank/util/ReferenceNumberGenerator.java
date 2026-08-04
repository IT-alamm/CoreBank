package com.corebank.util;

import com.corebank.constants.BankingConstants;

import java.util.UUID;

public final class ReferenceNumberGenerator {

    private ReferenceNumberGenerator() {
    }

    public static String transferReference() {
        return BankingConstants.TRANSFER_REFERENCE_PREFIX
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
