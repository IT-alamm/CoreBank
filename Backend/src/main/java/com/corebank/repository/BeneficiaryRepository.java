package com.corebank.repository;

import com.corebank.entity.Beneficiary;
import com.corebank.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {
    List<Beneficiary> findByCustomer(Customer customer);
    List<Beneficiary> findByCustomerCustomerId(Long customerId);
    Optional<Beneficiary> findByCustomerCustomerIdAndBeneficiaryAccount(Long customerId, String beneficiaryAccount);
    boolean existsByCustomerCustomerIdAndBeneficiaryAccount(Long customerId, String beneficiaryAccount);
}
