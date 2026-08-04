package com.corebank.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogDto {
    private Long auditId;
    private Long userId;
    private String action;
    private String ipAddress;
    private LocalDateTime createdAt;
}
