package com.standupsync.controller;

import com.standupsync.dto.ApiResponse;
import com.standupsync.dto.AuthDtos.AuthResponse;
import com.standupsync.dto.AuthDtos.LoginRequest;
import com.standupsync.dto.AuthDtos.RegisterRequest;
import com.standupsync.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.ok(authService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok(authService.login(request));
    }
}
