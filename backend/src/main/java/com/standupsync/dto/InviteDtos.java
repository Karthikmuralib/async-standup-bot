package com.standupsync.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

public class InviteDtos {

    public static class CreateInviteRequest {
        @Email @NotBlank
        public String email;
    }

    public static class InviteResponse {
        public Long id;
        public String email;
        public String status;
        public LocalDateTime createdAt;
        public LocalDateTime expiresAt;

        public InviteResponse(Long id, String email, String status, LocalDateTime createdAt, LocalDateTime expiresAt) {
            this.id = id;
            this.email = email;
            this.status = status;
            this.createdAt = createdAt;
            this.expiresAt = expiresAt;
        }
    }

    public static class AcceptInviteRequest {
        @NotBlank
        public String name;
        public String password; // required only if the invited email has no account yet
    }
}
