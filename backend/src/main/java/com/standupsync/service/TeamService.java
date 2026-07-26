package com.standupsync.service;

import com.standupsync.dto.TeamDtos.*;
import com.standupsync.entity.*;
import com.standupsync.exception.ForbiddenException;
import com.standupsync.exception.NotFoundException;
import com.standupsync.repository.TeamMemberRepository;
import com.standupsync.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;
    private final TeamMemberRepository teamMemberRepository;

    public TeamResponse createTeam(User creator, CreateTeamRequest req) {
        Team team = new Team();
        team.setName(req.name);
        team.setAdmin(creator);
        if (req.timezone != null) team.setTimezone(req.timezone);
        team = teamRepository.save(team);

        TeamMember membership = new TeamMember();
        membership.setTeam(team);
        membership.setUser(creator);
        membership.setRole(Role.ADMIN);
        teamMemberRepository.save(membership);

        return toResponse(team);
    }

    public List<MemberResponse> getMembers(Long teamId, User requester) {
        assertIsMember(teamId, requester.getId());
        return teamMemberRepository.findByTeamId(teamId).stream()
                .map(tm -> new MemberResponse(
                        tm.getUser().getId(),
                        tm.getUser().getName(),
                        tm.getUser().getEmail(),
                        tm.getRole().name()))
                .collect(Collectors.toList());
    }

    public TeamResponse updateConfig(Long teamId, User requester, UpdateConfigRequest req) {
        assertIsAdmin(teamId, requester.getId());
        Team team = getTeamOrThrow(teamId);

        if (req.cutoffTime != null) team.setStandupCutoffTime(req.cutoffTime);
        if (req.timezone != null) team.setTimezone(req.timezone);
        if (req.standupDays != null) team.setStandupDays(String.join(",", req.standupDays));

        team = teamRepository.save(team);
        return toResponse(team);
    }

    public Team getTeamOrThrow(Long teamId) {
        return teamRepository.findById(teamId)
                .orElseThrow(() -> new NotFoundException("Team not found: " + teamId));
    }

    /** Throws ForbiddenException unless the given user is an ADMIN of the given team. */
    public void assertIsAdmin(Long teamId, Long userId) {
        teamMemberRepository.findByTeamIdAndUserIdAndRole(teamId, userId, Role.ADMIN)
                .orElseThrow(() -> new ForbiddenException("Only a team admin can perform this action"));
    }

    /** Throws ForbiddenException unless the given user belongs to the team at all. */
    public void assertIsMember(Long teamId, Long userId) {
        if (!teamMemberRepository.existsByTeamIdAndUserId(teamId, userId)) {
            throw new ForbiddenException("You are not a member of this team");
        }
    }

    private TeamResponse toResponse(Team team) {
        List<String> days = Arrays.asList(team.getStandupDays().split(","));
        return new TeamResponse(
                team.getId(),
                team.getName(),
                team.getTimezone(),
                team.getStandupCutoffTime().toString(),
                days
        );
    }

    // for other services that just need the cutoff/timezone without a full DTO
    public LocalTime getCutoff(Long teamId) {
        return getTeamOrThrow(teamId).getStandupCutoffTime();
    }
}
