package com.example.backend.repository;

import com.example.backend.entity.ChatMessage;
import com.example.backend.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, String> {
    
    List<ChatMessage> findByRoomOrderByCreatedAtAsc(Room room);
    void deleteByRoom(Room room);
}