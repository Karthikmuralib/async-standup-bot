package com.standupsync.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AuthDtos {

    public static class RegisterRequest {
        @NotBlank
        public String name;

        @Email @NotBlank
        public String email;

        @Size(min = 8, message = "must be at least 8 characters")
        public String password;
    }

    public static class LoginRequest {
        @Email @NotBlank
        public String email;

        @NotBlank
        public String password;
    }

    public static class AuthResponse {
        public String token;
        public Long userId;
        public String name;
        public String email;

        public AuthResponse(String token, Long userId, String name, String email) {
            this.token = token;
            this.userId = userId;
            this.name = name;
            this.email = email;
        }
    }
}
