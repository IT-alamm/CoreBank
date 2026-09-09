package com.corebank.service.impl;

import com.corebank.dto.*;
import com.corebank.entity.Account;
import com.corebank.entity.Card;
import com.corebank.entity.Customer;
import com.corebank.entity.enums.CardStatus;
import com.corebank.exception.AccountNotFoundException;
import com.corebank.exception.ResourceNotFoundException;
import com.corebank.exception.UnauthorizedException;
import com.corebank.mapper.BankMapper;
import com.corebank.repository.AccountRepository;
import com.corebank.repository.CardRepository;
import com.corebank.repository.CustomerRepository;
import com.corebank.service.CardService;
import com.corebank.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final BankMapper bankMapper;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;

    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    @Transactional
    public CardDto applyCard(ApplyCardRequest request, String currentUserEmail) {
        Account account = accountRepository.findByAccountNumber(request.getAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException("Account not found: " + request.getAccountNumber()));
        ensureAccountBelongsToUser(account, currentUserEmail);

        String cardNumber = generateUniqueCardNumber();
        String expiry = LocalDate.now().plusYears(3).format(DateTimeFormatter.ofPattern("MM/yy"));
        String cvv = String.format("%03d", RANDOM.nextInt(1000));
        BigDecimal dailyLimit = request.getDailyLimit() != null ? request.getDailyLimit() : new BigDecimal("50000.00");

        Card card = Card.builder()
                .account(account)
                .cardNumber(cardNumber)
                .cardType(request.getCardType())
                .expiry(expiry)
                .cvv(cvv)
                .status(CardStatus.PENDING)
                .dailyLimit(dailyLimit)
                .build();

        Card saved = cardRepository.save(card);
        if (account.getCustomer() != null) {
            notificationService.createNotification(
                    account.getCustomer(),
                    "Card Application Received",
                    "Your " + saved.getCardType() + " card application for account " + account.getAccountNumber()
                            + " is PENDING approval."
            );
        }
        return bankMapper.toCardDto(saved);
    }

    @Override
    @Transactional
    public CardDto blockCard(Long cardId, String currentUserEmail) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + cardId));
        ensureCardBelongsToUser(card, currentUserEmail);
        card.setStatus(CardStatus.BLOCKED);
        Card saved = cardRepository.save(card);

        if (card.getAccount() != null && card.getAccount().getCustomer() != null) {
            notificationService.createNotification(
                    card.getAccount().getCustomer(),
                    "Card Blocked",
                    "Your card ending with " + card.getCardNumber().substring(12) + " has been blocked."
            );
        }

        return bankMapper.toCardDto(saved);
    }

    @Override
    @Transactional
    public CardDto unblockCard(Long cardId, String currentUserEmail) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + cardId));
        ensureCardBelongsToUser(card, currentUserEmail);
        card.setStatus(CardStatus.ACTIVE);
        Card saved = cardRepository.save(card);
        return bankMapper.toCardDto(saved);
    }

    @Override
    @Transactional
    public CardDto setDailyLimit(Long cardId, CardLimitRequest request, String currentUserEmail) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + cardId));
        ensureCardBelongsToUser(card, currentUserEmail);
        card.setDailyLimit(request.getDailyLimit());
        Card saved = cardRepository.save(card);
        return bankMapper.toCardDto(saved);
    }

    @Override
    @Transactional
    public void changePin(Long cardId, ChangePinRequest request, String currentUserEmail) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + cardId));
        ensureCardBelongsToUser(card, currentUserEmail);
        card.setPin(passwordEncoder.encode(request.getNewPin()));
        cardRepository.save(card);

        if (card.getAccount() != null && card.getAccount().getCustomer() != null) {
            notificationService.createNotification(
                    card.getAccount().getCustomer(),
                    "Security Alert - PIN Changed",
                    "PIN for card ending with " + card.getCardNumber().substring(12) + " was successfully updated."
            );
        }
    }

    @Override
    public List<CardDto> getMyCards(String currentUserEmail) {
        Customer customer = customerRepository.findByUserEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for user: " + currentUserEmail));
        return cardRepository.findByAccountCustomerCustomerId(customer.getCustomerId()).stream()
                .map(bankMapper::toCardDto)
                .toList();
    }

    @Override
    public List<CardDto> getAllCards() {
        return cardRepository.findAll().stream()
                .map(bankMapper::toCardDto)
                .toList();
    }

    @Override
    @Transactional
    public CardDto approveCard(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + cardId));
        card.setStatus(CardStatus.ACTIVE);
        Card saved = cardRepository.save(card);

        if (card.getAccount() != null && card.getAccount().getCustomer() != null) {
            notificationService.createNotification(
                    card.getAccount().getCustomer(),
                    "Card Application Approved",
                    "Your card ending with " + card.getCardNumber().substring(12) + " has been approved and activated."
            );
        }
        return bankMapper.toCardDto(saved);
    }

    @Override
    @Transactional
    public CardDto rejectCard(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + cardId));
        card.setStatus(CardStatus.REJECTED);
        Card saved = cardRepository.save(card);
        return bankMapper.toCardDto(saved);
    }

    private String generateUniqueCardNumber() {
        String cardNumber;
        do {
            long number = 4000000000000000L + (long) (RANDOM.nextDouble() * 900000000000000L);
            cardNumber = String.valueOf(number);
        } while (cardRepository.existsByCardNumber(cardNumber));
        return cardNumber;
    }

    private void ensureCardBelongsToUser(Card card, String email) {
        ensureAccountBelongsToUser(card.getAccount(), email);
    }

    private void ensureAccountBelongsToUser(Account account, String email) {
        if (account == null || account.getCustomer() == null || account.getCustomer().getUser() == null
                || !email.equalsIgnoreCase(account.getCustomer().getUser().getEmail())) {
            throw new UnauthorizedException("You are not authorized to manage this card or account");
        }
    }
}
