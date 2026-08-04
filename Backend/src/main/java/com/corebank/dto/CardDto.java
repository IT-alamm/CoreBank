package com.corebank.dto;

import com.corebank.entity.enums.CardStatus;
import com.corebank.entity.enums.CardType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CardDto {
    private Long cardId;
    private String accountNumber;
    private String cardNumber;
    private CardType cardType;
    private String expiry;
    private CardStatus status;
    private BigDecimal dailyLimit;
}
