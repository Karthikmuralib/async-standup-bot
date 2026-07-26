package com.standupsync.controller;

import com.standupsync.dto.ApiResponse;
import com.standupsync.dto.AuthDtos.AuthResponse;
import com.standupsync.dto.InviteDtos.*;
import com.standupsync.entity.User;
import com.standupsync.security.CurrentUserResolver;
import com.standupsync.service.InviteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class InviteController {

    private final InviteService inviteService;
    private final CurrentUserResolver currentUserResolver;

    /** ADMIN only — enforced inside InviteService via TeamService.assertIsAdmin. */
    @PostMapping("/api/teams/{teamId}/invites")
    public ApiResponse<InviteResponse> createInvite(@PathVariable Long teamId,
                                                     @Valid @RequestBody CreateInviteRequest request) {
        User user = currentUserResolver.getCurrentUser();
        return ApiResponse.ok(inviteService.createInvite(teamId, user, request));
    }

    /** ADMIN only. */
    @GetMapping("/api/teams/{teamId}/invites")
    public ApiResponse<List<InviteResponse>> listInvites(@PathVariable Long teamId) {
        User user = currentUserResolver.getCurrentUser();
        return ApiResponse.ok(inviteService.listInvites(teamId, user));
    }

    /** ADMIN only. */
    @DeleteMapping("/api/teams/{teamId}/invites/{inviteId}")
    public ApiResponse<Void> revokeInvite(@PathVariable Long teamId, @PathVariable Long inviteId) {
        User user = currentUserResolver.getCurrentUser();
        inviteService.revokeInvite(teamId, inviteId, user);
        return ApiResponse.ok(null);
    }

    /** Public (no auth) — this is how a newly invited person joins; see SecurityConfig permitAll. */
    @PostMapping("/api/teams/join/{token}")
    public ApiResponse<AuthResponse> acceptInvite(@PathVariable String token,
                                                   @RequestBody AcceptInviteRequest request) {
        return ApiResponse.ok(inviteService.acceptInvite(token, request));
    }
}
