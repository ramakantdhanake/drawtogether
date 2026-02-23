package com.example.backend.controller;

import com.example.backend.dto.Dto;
import com.example.backend.service.ChatService;
import com.example.backend.service.RoomService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
public class WebSocketController {

    private final SimpMessagingTemplate broker;
    private final ChatService chatService;
    private final RoomService roomService;

    public WebSocketController(SimpMessagingTemplate broker,
                                ChatService chatService,
                                RoomService roomService) {
        this.broker = broker;
        this.chatService = chatService;
        this.roomService = roomService;
    }

    /**
     * Client sends to: /app/draw
     * Server broadcasts to: /topic/{roomId}
     *
     * Payload: { "type": "chat", "message": "{\"shape\":{...}}", "roomId": "abc" }
     */
    @MessageMapping("/draw")
    public void draw(@Payload Dto.ShapeMessage msg, Principal principal) {
        String userId = principal != null ? principal.getName() : null;

        // Persist shape to PostgreSQL
        chatService.saveShape(msg.getRoomId(), userId, msg.getMessage());

        // Broadcast to all users in the room
        msg.setUserId(userId);
        broker.convertAndSend("/topic/" + msg.getRoomId(), msg);
    }

    /**
     * Client sends to: /app/join
     * Creates room if it doesn't exist.
     */
    @MessageMapping("/join")
    public void join(@Payload Dto.ShapeMessage msg, Principal principal) {
        String userId = principal != null ? principal.getName() : null;
        roomService.getOrCreateEntity(msg.getRoomId(), userId);
        System.out.println("User " + userId + " joined room: " + msg.getRoomId());
    }

    /**
     * Client sends to: /app/clear
     * Clears all shapes in the room.
     */
    @MessageMapping("/clear")
    public void clear(@Payload Dto.ShapeMessage msg, Principal principal) {
        try {
            chatService.clearCanvas(msg.getRoomId());
            // Notify all users to clear their canvas
            broker.convertAndSend("/topic/" + msg.getRoomId(),
                new Dto.ShapeMessage("clear", null, msg.getRoomId(), null));
        } catch (Exception e) {
            System.err.println("Clear error: " + e.getMessage());
        }
    }
}