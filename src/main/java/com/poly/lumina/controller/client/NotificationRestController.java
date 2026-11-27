package com.poly.lumina.controller.client;

import com.poly.lumina.dto.NotificationDto;
import com.poly.lumina.security.CustomUserDetails;
import com.poly.lumina.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationRestController {

    private final NotificationService notificationService;

    /** Kết quả phân trang gọn cho JS ở header. */
    public record NotificationPage(List<NotificationDto> content, int number, int totalPages) {
    }

    @GetMapping
    public NotificationPage list(@AuthenticationPrincipal CustomUserDetails principal,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "3") int size) {
        Page<NotificationDto> result = notificationService.getForUser(principal.getId(), page, size);
        return new NotificationPage(result.getContent(), result.getNumber(), result.getTotalPages());
    }

    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount(@AuthenticationPrincipal CustomUserDetails principal) {
        return Map.of("count", notificationService.countUnread(principal.getId()));
    }

    @PostMapping("/{id}/read")
    public Map<String, Boolean> markAsRead(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails principal) {
        notificationService.markAsRead(id, principal.getId());
        return Map.of("success", true);
    }
}
