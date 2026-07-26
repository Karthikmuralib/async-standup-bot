package com.standupsync.controller;

import com.standupsync.dto.ApiResponse;
import com.standupsync.dto.DigestDtos.DigestResponse;
import com.standupsync.entity.User;
import com.standupsync.security.CurrentUserResolver;
import com.standupsync.service.DigestService;
import com.standupsync.service.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/digests")
@RequiredArgsConstructor
public class DigestController {

    private final DigestService digestService;
    private final TeamService teamService;
    private final CurrentUserResolver currentUserResolver;

    @GetMapping("/team/{teamId}/date/{date}")
    public ApiResponse<DigestResponse> getDigest(
            @PathVariable Long teamId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        User user = currentUserResolver.getCurrentUser();
        teamService.assertIsMember(teamId, user.getId());
        return ApiResponse.ok(digestService.getDigest(teamId, date));
    }
}
