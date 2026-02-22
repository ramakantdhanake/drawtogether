package com.drawtogether.repository;

import com.drawtogether.entity.ChatMessage;
import com.drawtogether.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, String> {
    List<ChatMessage> findByRoomOrderByCreatedAtAsc(Room room);
    void deleteByRoom(Room room);
}