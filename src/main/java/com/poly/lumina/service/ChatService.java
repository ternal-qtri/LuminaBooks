package com.poly.lumina.service;

import com.poly.lumina.dto.ChatMessageDto;
import com.poly.lumina.entity.ChatMessage;
import com.poly.lumina.entity.ChatRoom;
import com.poly.lumina.entity.User;
import com.poly.lumina.exception.BusinessException;
import com.poly.lumina.exception.NotFoundException;
import com.poly.lumina.repository.ChatMessageRepository;
import com.poly.lumina.repository.ChatRoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/** Mỗi khách hàng có đúng một phòng chat; nhân viên (STAFF/ADMIN) trả lời trong phòng đó. */
@Service
@RequiredArgsConstructor
public class ChatService {

    private static final int MAX_LENGTH = 1000;

    private final ChatRoomRepository roomRepository;
    private final ChatMessageRepository messageRepository;
    private final UserService userService;

    @Transactional
    public ChatRoom getOrCreateRoom(Long customerId) {
        User customer = userService.getById(customerId);
        return roomRepository.findByCustomer(customer).orElseGet(() -> {
            ChatRoom room = new ChatRoom();
            room.setCustomer(customer);
            room.setCreatedAt(Instant.now());
            return roomRepository.save(room);
        });
    }

    @Transactional(readOnly = true)
    public List<ChatRoom> getAllRooms() {
        return roomRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public ChatRoom getRoom(Long roomId) {
        return roomRepository.findWithCustomerById(roomId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy phòng chat #" + roomId));
    }

    @Transactional(readOnly = true)
    public List<ChatMessageDto> getMessages(Long roomId) {
        return messageRepository.findByRoom_IdOrderByCreatedAtAsc(roomId).stream()
                .map(ChatMessageDto::from)
                .toList();
    }

    /**
     * Lưu tin nhắn. Khách hàng luôn gửi vào phòng của chính mình (roomId bị bỏ qua),
     * nhân viên phải chỉ rõ phòng muốn trả lời.
     */
    @Transactional
    public ChatMessage send(Long senderId, boolean senderIsStaff, Long roomId, String text) {
        String content = text == null ? "" : text.trim();
        if (content.isEmpty() || content.length() > MAX_LENGTH) {
            throw new BusinessException("Tin nhắn phải từ 1 đến " + MAX_LENGTH + " ký tự");
        }

        ChatRoom room = senderIsStaff ? getRoom(roomId) : getOrCreateRoom(senderId);

        ChatMessage message = new ChatMessage();
        message.setRoom(room);
        message.setSender(userService.getById(senderId));
        message.setMessage(content);
        message.setCreatedAt(Instant.now());
        return messageRepository.save(message);
    }
}
