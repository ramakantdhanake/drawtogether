package com.example.backend.controller;

import com.example.backend.service.RoomService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    /**
     * POST /api/rooms/{roomId}
     * Creates a room or returns existing one.
     */
    @PostMapping("/{roomId}")
    public ResponseEntity<?> joinOrCreate(
            @PathVariable String roomId,
            @AuthenticationPrincipal String userId) {
        try {
            return ResponseEntity.ok(roomService.getOrCreate(roomId, userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }
}