package com.corebank.service;

import com.corebank.dto.NotificationDto;
import com.corebank.entity.Customer;

import java.util.List;

public interface NotificationService {
    NotificationDto createNotification(Customer customer, String title, String message);
    List<NotificationDto> getNotificationsForCustomer(String currentUserEmail);
    NotificationDto markAsRead(Long notificationId);
}
