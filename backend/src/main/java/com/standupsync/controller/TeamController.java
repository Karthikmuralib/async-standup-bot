package com.standupsync.controller;

import com.standupsync.dto.ApiResponse;
import com.standupsync.dto.TeamDtos.*;
import com.standupsync.entity.User;
import com.standupsync.security.CurrentUserResolver;
import com.standupsync.service.TeamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;
    private final CurrentUserResolver currentUserResolver;

    @PostMapping
    public ApiResponse<TeamResponse> createTeam(@Valid @RequestBody CreateTeamRequest request) {
        User user = currentUserResolver.getCurrentUser();
        return ApiResponse.ok(teamService.createTeam(user, request));
    }

    @GetMapping("/{teamId}/members")
    public ApiResponse<List<MemberResponse>> getMembers(@PathVariable Long teamId) {
        User user = currentUserResolver.getCurrentUser();
        return ApiResponse.ok(teamService.getMembers(teamId, user));
    }

    /** ADMIN only — enforced inside TeamService.updateConfig via assertIsAdmin. */
    @PutMapping("/{teamId}/config")
    public ApiResponse<TeamResponse> updateConfig(@PathVariable Long teamId,
                                                   @RequestBody UpdateConfigRequest request) {
        User user = currentUserResolver.getCurrentUser();
        return ApiResponse.ok(teamService.updateConfig(teamId, user, request));
    }
}
