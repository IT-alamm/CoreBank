package com.corebank.dto;

import com.corebank.entity.enums.NotificationStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationDto {
    private Long notificationId;
    private Long customerId;
    private String title;
    private String message;
    private NotificationStatus status;
    private LocalDateTime createdAt;
}
