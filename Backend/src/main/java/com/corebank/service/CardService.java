package com.corebank.service;

import com.corebank.dto.*;

import java.util.List;

public interface CardService {
    CardDto applyCard(ApplyCardRequest request, String currentUserEmail);
    CardDto blockCard(Long cardId, String currentUserEmail);
    CardDto unblockCard(Long cardId, String currentUserEmail);
    CardDto setDailyLimit(Long cardId, CardLimitRequest request, String currentUserEmail);
    void changePin(Long cardId, ChangePinRequest request, String currentUserEmail);
    List<CardDto> getMyCards(String currentUserEmail);
    List<CardDto> getAllCards();
    CardDto approveCard(Long cardId);
    CardDto rejectCard(Long cardId);
}
