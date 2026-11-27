package com.poly.lumina.service;

import com.poly.lumina.dto.NotificationDto;
import com.poly.lumina.entity.Notification;
import com.poly.lumina.entity.User;
import com.poly.lumina.exception.NotFoundException;
import com.poly.lumina.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional
    public void send(User user, String title, String content) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setIsRead(false);
        notification.setCreatedAt(Instant.now());
        notificationRepository.save(notification);
    }

    @Transactional(readOnly = true)
    public Page<NotificationDto> getForUser(Long userId, int page, int size) {
        return notificationRepository.findByUser_IdOrderByCreatedAtDesc(userId, PageRequest.of(page, size))
                .map(NotificationDto::from);
    }

    @Transactional(readOnly = true)
    public long countUnread(Long userId) {
        return notificationRepository.countByUser_IdAndIsReadFalse(userId);
    }

    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findById(notificationId)
                .filter(n -> n.getUser().getId().equals(userId))
                .orElseThrow(() -> new NotFoundException("Không tìm thấy thông báo"));
        notification.setIsRead(true);
    }
}
