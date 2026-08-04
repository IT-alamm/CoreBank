package com.corebank.repository;

import com.corebank.entity.Customer;
import com.corebank.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByCustomerOrderByCreatedAtDesc(Customer customer);
    List<Notification> findByCustomerCustomerIdOrderByCreatedAtDesc(Long customerId);
}
