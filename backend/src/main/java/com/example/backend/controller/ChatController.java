package com.example.backend.controller;

import com.example.backend.service.ChatService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * GET /api/chat/{roomId}
     * Returns all saved shapes for the room.
     * Called by SvelteKit on canvas load.
     */
    @GetMapping("/{roomId}")
    public ResponseEntity<?> getShapes(@PathVariable String roomId) {
        return ResponseEntity.ok(Map.of("message", chatService.getShapes(roomId)));
    }

    /**
     * DELETE /api/chat/{roomId}
     * Clears all shapes from a room (clear canvas).
     */
    @DeleteMapping("/{roomId}")
    public ResponseEntity<?> clearCanvas(@PathVariable String roomId) {
        try {
            chatService.clearCanvas(roomId);
            return ResponseEntity.ok(Map.of("message", "Canvas cleared"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}