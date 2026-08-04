package com.corebank.repository;

import com.corebank.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByReferenceNumber(String referenceNumber);

    Page<Transaction> findByFromAccountOrToAccount(String fromAccount, String toAccount, Pageable pageable);

    @Query("SELECT t FROM Transaction t WHERE t.createdAt >= :startDate AND t.createdAt <= :endDate")
    Page<Transaction> findByDateRange(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate, Pageable pageable);

    @Query("SELECT t FROM Transaction t WHERE (t.fromAccount = :acc OR t.toAccount = :acc) AND t.createdAt >= :startDate AND t.createdAt <= :endDate")
    Page<Transaction> findByAccountAndDateRange(@Param("acc") String acc, @Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate, Pageable pageable);

    long countByCreatedAtAfter(LocalDateTime startOfDay);
}
