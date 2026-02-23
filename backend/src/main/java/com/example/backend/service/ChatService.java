package com.example.backend.service;

import com.example.backend.dto.Dto;
import com.example.backend.entity.ChatMessage;
import com.example.backend.entity.Room;
import com.example.backend.repository.ChatMessageRepository;
import com.example.backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChatService {

    private final ChatMessageRepository chatRepo;
    private final UserRepository userRepo;
    private final RoomService roomService;

    public ChatService(ChatMessageRepository chatRepo, UserRepository userRepo, RoomService roomService) {
        this.chatRepo = chatRepo;
        this.userRepo = userRepo;
        this.roomService = roomService;
    }

    public List<Dto.ChatMessageResponse> getShapes(String roomId) {
        try {
            Room room = roomService.getRoom(roomId);
            return chatRepo.findByRoomOrderByCreatedAtAsc(room).stream()
                .map(m -> new Dto.ChatMessageResponse(
                    m.getId(),
                    m.getMessage(),
                    m.getUser() != null ? m.getUser().getId() : null,
                    m.getCreatedAt().toString()
                ))
                .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            // Room doesn't exist yet - return empty list
            return List.of();
        }
    }

    @Transactional
    public void saveShape(String roomId, String userId, String messageJson) {
        Room room = roomService.getOrCreateEntity(roomId, userId);

        ChatMessage msg = new ChatMessage();
        msg.setRoom(room);
        msg.setMessage(messageJson);

        if (userId != null) {
            userRepo.findById(userId).ifPresent(msg::setUser);
        }

        chatRepo.save(msg);
    }

    @Transactional
    public void clearCanvas(String roomId) {
        Room room = roomService.getRoom(roomId);
        chatRepo.deleteByRoom(room);
    }
}