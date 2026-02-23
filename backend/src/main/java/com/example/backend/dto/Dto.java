package com.example.backend.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.AllArgsConstructor;

public class Dto {

    // ── Auth ──────────────────────────────────────────────────

    @Data
    public static class SignupRequest {
        @Email(message = "Invalid email")
        @NotBlank(message = "Email required")
        private String email;

        @NotBlank(message = "Password required")
        @Size(min = 6, message = "Password must be at least 6 characters")
        private String password;
    }

    @Data
    public static class SigninRequest {
        @NotBlank(message = "Email required")
        private String email;

        @NotBlank(message = "Password required")
        private String password;
    }

    @Data
    @AllArgsConstructor
    public static class AuthResponse {
        private String token;
        private String userId;
        private String email;
    }

    // ── WebSocket ─────────────────────────────────────────────

    @Data
    @AllArgsConstructor
    public static class ShapeMessage {
        private String type;     // "chat"
        private String message;  // JSON: {"shape":{...}}
        private String roomId;
        private String userId;
    }

    // ── Chat ──────────────────────────────────────────────────

    @Data
    @AllArgsConstructor
    public static class ChatMessageResponse {
        private String id;
        private String message;
        private String userId;
        private String createdAt;
    }

    // ── Room ──────────────────────────────────────────────────

    @Data
    @AllArgsConstructor
    public static class RoomResponse {
        private String id;
        private String roomId;
        private String createdAt;
    }
}