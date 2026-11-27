package com.poly.lumina.dto;

import com.poly.lumina.entity.Notification;

import java.time.Instant;

public record NotificationDto(Long id, String title, String content, boolean isRead, Instant createdAt) {
    public static NotificationDto from(Notification n) {
        return new NotificationDto(n.getId(), n.getTitle(), n.getContent(), Boolean.TRUE.equals(n.getIsRead()), n.getCreatedAt());
    }
}
