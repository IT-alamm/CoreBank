package com.corebank.repository;

import com.corebank.entity.Account;
import com.corebank.entity.Card;
import com.corebank.entity.enums.CardStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {
    Optional<Card> findByCardNumber(String cardNumber);
    List<Card> findByAccount(Account account);
    List<Card> findByAccountCustomerCustomerId(Long customerId);
    long countByStatus(CardStatus status);
    boolean existsByCardNumber(String cardNumber);
}
