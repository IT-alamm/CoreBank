package com.corebank.service.impl;

import com.corebank.dto.NotificationDto;
import com.corebank.entity.Customer;
import com.corebank.entity.Notification;
import com.corebank.entity.enums.NotificationStatus;
import com.corebank.exception.ResourceNotFoundException;
import com.corebank.mapper.BankMapper;
import com.corebank.repository.CustomerRepository;
import com.corebank.repository.NotificationRepository;
import com.corebank.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final CustomerRepository customerRepository;
    private final BankMapper bankMapper;

    @Override
    @Transactional
    public NotificationDto createNotification(Customer customer, String title, String message) {
        Notification notification = Notification.builder()
                .customer(customer)
                .title(title)
                .message(message)
                .status(NotificationStatus.UNREAD)
                .build();
        Notification saved = notificationRepository.save(notification);
        return bankMapper.toNotificationDto(saved);
    }

    @Override
    public List<NotificationDto> getNotificationsForCustomer(String currentUserEmail) {
        Customer customer = customerRepository.findByUserEmail(currentUserEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Customer profile not found for email: " + currentUserEmail));
        return notificationRepository.findByCustomerOrderByCreatedAtDesc(customer).stream()
                .map(bankMapper::toNotificationDto)
                .toList();
    }

    @Override
    @Transactional
    public NotificationDto markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));
        notification.setStatus(NotificationStatus.READ);
        Notification updated = notificationRepository.save(notification);
        return bankMapper.toNotificationDto(updated);
    }
}
