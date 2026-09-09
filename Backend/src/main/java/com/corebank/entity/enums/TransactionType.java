package com.corebank.entity.enums;

public enum TransactionType {
    DEPOSIT,
    WITHDRAWAL,
    TRANSFER,
    // NOTE: keep <= 8 chars — transactions.transaction_type column fits "TRANSFER"
    EXTERNAL
}
