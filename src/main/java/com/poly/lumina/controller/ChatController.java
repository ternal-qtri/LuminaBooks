package com.poly.lumina.controller;

import com.poly.lumina.dto.ChatMessageDto;
import com.poly.lumina.entity.ChatMessage;
import com.poly.lumina.entity.ChatRoom;
import com.poly.lumina.security.CustomUserDetails;
import com.poly.lumina.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/** Chat hỗ trợ giữa khách hàng và nhân viên: 2 trang HTML + 1 handler STOMP. */
@Controller
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    /** Nội dung client gửi lên qua /app/chat.send (khách hàng không cần roomId). */
    public record SendMessageRequest(Long roomId, String message) {
    }

    @GetMapping("/chat-support")
    public String customerChat(@AuthenticationPrincipal CustomUserDetails principal, Model model) {
        if (principal.isStaff()) {
            return "redirect:/admin/chat-admin";
        }
        ChatRoom room = chatService.getOrCreateRoom(principal.getId());
        model.addAttribute("messages", chatService.getMessages(room.getId()));
        return "page/client/chat-support";
    }

    @GetMapping("/admin/chat-admin")
    public String staffChat(@RequestParam(required = false) Long roomId, Model model) {
        List<ChatRoom> rooms = chatService.getAllRooms();
        ChatRoom current = roomId != null ? chatService.getRoom(roomId)
                : rooms.isEmpty() ? null : rooms.getFirst();

        model.addAttribute("rooms", rooms);
        model.addAttribute("currentRoom", current);
        model.addAttribute("messages", current == null ? List.of() : chatService.getMessages(current.getId()));
        return "page/admin/chat-admin";
    }

    @MessageMapping("/chat.send")
    public void send(SendMessageRequest request, Authentication authentication) {
        CustomUserDetails sender = (CustomUserDetails) authentication.getPrincipal();
        ChatMessage saved = chatService.send(sender.getId(), sender.isStaff(), request.roomId(), request.message());

        ChatMessageDto dto = ChatMessageDto.from(saved);
        messagingTemplate.convertAndSendToUser(saved.getRoom().getCustomer().getUsername(), "/queue/chat", dto);
        messagingTemplate.convertAndSend("/topic/admin/chat", dto);
    }
}
