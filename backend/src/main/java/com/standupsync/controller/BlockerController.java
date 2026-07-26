package com.standupsync.controller;

import com.standupsync.dto.ApiResponse;
import com.standupsync.entity.User;
import com.standupsync.security.CurrentUserResolver;
import com.standupsync.service.BlockerService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/blockers")
@RequiredArgsConstructor
public class BlockerController {

    private final BlockerService blockerService;
    private final CurrentUserResolver currentUserResolver;

    @PutMapping("/{standupUpdateId}/resolve")
    public ApiResponse<Void> resolve(@PathVariable Long standupUpdateId) {
        User user = currentUserResolver.getCurrentUser();
        blockerService.resolve(standupUpdateId, user);
        return ApiResponse.ok(null);
    }
}
