package com.standupsync.controller;

import com.standupsync.dto.ApiResponse;
import com.standupsync.dto.StandupDtos.*;
import com.standupsync.entity.User;
import com.standupsync.security.CurrentUserResolver;
import com.standupsync.service.StandupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/standups")
@RequiredArgsConstructor
public class StandupController {

    private final StandupService standupService;
    private final CurrentUserResolver currentUserResolver;

    @PostMapping
    public ApiResponse<UpdateResponse> submit(@Valid @RequestBody SubmitUpdateRequest request) {
        User user = currentUserResolver.getCurrentUser();
        return ApiResponse.ok(standupService.submit(user, request));
    }

    @PutMapping("/{id}")
    public ApiResponse<UpdateResponse> edit(@PathVariable Long id, @RequestBody EditUpdateRequest request) {
        User user = currentUserResolver.getCurrentUser();
        return ApiResponse.ok(standupService.edit(id, user, request));
    }

    @GetMapping("/team/{teamId}/date/{date}")
    public ApiResponse<TeamFeedResponse> getTeamFeed(
            @PathVariable Long teamId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        User user = currentUserResolver.getCurrentUser();
        return ApiResponse.ok(standupService.getTeamFeed(teamId, date, user));
    }

    @GetMapping("/user/{userId}/history")
    public ApiResponse<List<UpdateResponse>> getUserHistory(@PathVariable Long userId) {
        User user = currentUserResolver.getCurrentUser();
        return ApiResponse.ok(standupService.getUserHistory(userId, user));
    }
}
