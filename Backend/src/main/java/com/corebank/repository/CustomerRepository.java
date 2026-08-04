package com.corebank.repository;

import com.corebank.entity.Customer;
import com.corebank.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByUser(User user);
    Optional<Customer> findByUserId(Long userId);
    Optional<Customer> findByUserEmail(String email);
    boolean existsByAadhaar(String aadhaar);
    boolean existsByPan(String pan);
}
