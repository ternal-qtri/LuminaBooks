package com.poly.lumina.repository;

import com.poly.lumina.entity.ChatRoom;
import com.poly.lumina.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {
    Optional<ChatRoom> findByCustomer(User customer);

    @EntityGraph(attributePaths = "customer")
    Optional<ChatRoom> findWithCustomerById(Long id);

    @EntityGraph(attributePaths = "customer")
    List<ChatRoom> findAllByOrderByCreatedAtDesc();
}
