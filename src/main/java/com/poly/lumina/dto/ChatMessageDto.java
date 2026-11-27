package com.poly.lumina.dto;

import com.poly.lumina.entity.ChatMessage;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/** Tin nhắn gửi cho giao diện (cả khi render trang lẫn khi đẩy qua WebSocket). */
public record ChatMessageDto(Long roomId, String senderName, String message, String time, boolean fromStaff) {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm dd/MM").withZone(ZoneId.systemDefault());

    public static ChatMessageDto from(ChatMessage m) {
        boolean fromStaff = !m.getSender().getId().equals(m.getRoom().getCustomer().getId());
        return new ChatMessageDto(m.getRoom().getId(), m.getSender().getFullname(), m.getMessage(),
                TIME_FORMAT.format(m.getCreatedAt()), fromStaff);
    }
}
