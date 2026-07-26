package com.standupsync.service;

import com.standupsync.dto.AuthDtos.AuthResponse;
import com.standupsync.dto.InviteDtos.AcceptInviteRequest;
import com.standupsync.dto.InviteDtos.CreateInviteRequest;
import com.standupsync.dto.InviteDtos.InviteResponse;
import com.standupsync.entity.*;
import com.standupsync.exception.BadRequestException;
import com.standupsync.exception.NotFoundException;
import com.standupsync.repository.InviteRepository;
import com.standupsync.repository.TeamMemberRepository;
import com.standupsync.repository.UserRepository;
import com.standupsync.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Handles targeted, single-use, expiring email invites.
 * There is intentionally NO open/shareable invite link (see docs/SRS.md NFR7) —
 * every invite is bound to one specific email address, and only team ADMINs
 * may create, list, or revoke invites (enforced via TeamService.assertIsAdmin).
 */
@Service
@RequiredArgsConstructor
public class InviteService {

    private final InviteRepository inviteRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final UserRepository userRepository;
    private final TeamService teamService;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Value("${app.invite.expiry-days}")
    private long expiryDays;

    @Value("${app.frontend.join-url-base}")
    private String joinUrlBase;

    public InviteResponse createInvite(Long teamId, User requester, CreateInviteRequest req) {
        teamService.assertIsAdmin(teamId, requester.getId());

        if (inviteRepository.existsByTeamIdAndEmailAndStatus(teamId, req.email, InviteStatus.PENDING)) {
            throw new BadRequestException("There's already a pending invite for this email");
        }

        Team team = teamService.getTeamOrThrow(teamId);

        Invite invite = new Invite();
        invite.setTeam(team);
        invite.setEmail(req.email);
        invite.setToken(UUID.randomUUID().toString());
        invite.setInvitedBy(requester);
        invite.setStatus(InviteStatus.PENDING);
        invite.setExpiresAt(LocalDateTime.now().plusDays(expiryDays));
        invite = inviteRepository.save(invite);

        emailService.sendInviteEmail(req.email, team.getName(), joinUrlBase + invite.getToken());

        return toResponse(invite);
    }

    public List<InviteResponse> listInvites(Long teamId, User requester) {
        teamService.assertIsAdmin(teamId, requester.getId());
        return inviteRepository.findByTeamIdOrderByCreatedAtDesc(teamId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public void revokeInvite(Long teamId, Long inviteId, User requester) {
        teamService.assertIsAdmin(teamId, requester.getId());
        Invite invite = inviteRepository.findById(inviteId)
                .orElseThrow(() -> new NotFoundException("Invite not found"));

        if (!invite.getTeam().getId().equals(teamId)) {
            throw new NotFoundException("Invite not found for this team");
        }
        invite.setStatus(InviteStatus.REVOKED);
        inviteRepository.save(invite);
    }

    /**
     * Accepts an invite. Succeeds only if the token is valid, not expired/revoked,
     * and the accepting request is for the exact email the invite was sent to.
     * Creates the user account if it doesn't exist yet, then adds them as MEMBER.
     */
    public AuthResponse acceptInvite(String token, AcceptInviteRequest req) {
        Invite invite = inviteRepository.findByToken(token)
                .orElseThrow(() -> new BadRequestException("Invalid invite link"));

        if (invite.getStatus() != InviteStatus.PENDING) {
            throw new BadRequestException("This invite is no longer valid (" + invite.getStatus() + ")");
        }
        if (invite.getExpiresAt().isBefore(LocalDateTime.now())) {
            invite.setStatus(InviteStatus.EXPIRED);
            inviteRepository.save(invite);
            throw new BadRequestException("This invite has expired");
        }

        User user = userRepository.findByEmail(invite.getEmail()).orElseGet(() -> {
            if (req.password == null || req.password.length() < 8) {
                throw new BadRequestException("Password (min 8 characters) is required to create your account");
            }
            User newUser = new User();
            newUser.setName(req.name);
            newUser.setEmail(invite.getEmail());
            newUser.setPasswordHash(passwordEncoder.encode(req.password));
            return userRepository.save(newUser);
        });

        if (!teamMemberRepository.existsByTeamIdAndUserId(invite.getTeam().getId(), user.getId())) {
            TeamMember membership = new TeamMember();
            membership.setTeam(invite.getTeam());
            membership.setUser(user);
            membership.setRole(Role.MEMBER);
            teamMemberRepository.save(membership);
        }

        invite.setStatus(InviteStatus.ACCEPTED);
        inviteRepository.save(invite);

        String jwt = jwtUtil.generateToken(user.getId(), user.getEmail());
        return new AuthResponse(jwt, user.getId(), user.getName(), user.getEmail());
    }

    private InviteResponse toResponse(Invite invite) {
        return new InviteResponse(
                invite.getId(),
                invite.getEmail(),
                invite.getStatus().name(),
                invite.getCreatedAt(),
                invite.getExpiresAt()
        );
    }
}
