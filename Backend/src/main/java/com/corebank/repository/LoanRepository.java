package com.corebank.repository;

import com.corebank.entity.Customer;
import com.corebank.entity.Loan;
import com.corebank.entity.enums.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface LoanRepository extends JpaRepository<Loan, Long> {
    List<Loan> findByCustomer(Customer customer);
    List<Loan> findByCustomerCustomerId(Long customerId);
    List<Loan> findByStatus(LoanStatus status);
    long countByStatus(LoanStatus status);
    long countByCreatedAtAfter(LocalDateTime startOfDay);
}
