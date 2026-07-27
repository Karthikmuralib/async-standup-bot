package com.standupsync.service;

import com.standupsync.dto.StandupDtos.*;
import com.standupsync.entity.*;
import com.standupsync.exception.BadRequestException;
import com.standupsync.exception.ForbiddenException;
import com.standupsync.exception.NotFoundException;
import com.standupsync.repository.StandupUpdateRepository;
import com.standupsync.repository.TeamMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StandupService {

    private static final Set<String> BLOCKER_KEYWORDS = Set.of(
            "stuck", "blocked", "waiting on", "waiting for", "can't proceed", "cannot proceed"
    );

    // Common words ignored when comparing "today" text for overlap detection.
    private static final Set<String> STOPWORDS = Set.of(
            "the", "a", "an", "on", "in", "to", "for", "and", "of", "with", "is", "are",
            "will", "working", "work", "today", "i", "my", "me", "this", "that", "it"
    );

    private final StandupUpdateRepository standupUpdateRepository;
    private final TeamMemberRepository teamMemberRepository;
    private final TeamService teamService;

    @Transactional
    public UpdateResponse submit(User user, SubmitUpdateRequest req) {
        teamService.assertIsMember(req.teamId, user.getId());

        LocalDate today = LocalDate.now();
        if (standupUpdateRepository.findByTeamIdAndUserIdAndUpdateDate(req.teamId, user.getId(), today).isPresent()) {
            throw new BadRequestException("You've already submitted today's update — use edit instead");
        }

        assertBeforeCutoff(req.teamId);

        StandupUpdate update = new StandupUpdate();
        update.setTeam(teamService.getTeamOrThrow(req.teamId));
        update.setUser(user);
        update.setUpdateDate(today);
        update.setYesterdayText(req.yesterday);
        update.setTodayText(req.today);
        update.setBlockersText(normalize(req.blockers));

        update = standupUpdateRepository.save(update);
        return toResponse(update);
    }

    @Transactional
    public UpdateResponse edit(Long updateId, User user, EditUpdateRequest req) {
        StandupUpdate update = standupUpdateRepository.findById(updateId)
                .orElseThrow(() -> new NotFoundException("Update not found"));

        if (!update.getUser().getId().equals(user.getId())) {
            throw new ForbiddenException("You can only edit your own update");
        }
        assertBeforeCutoff(update.getTeam().getId());

        if (req.yesterday != null) update.setYesterdayText(req.yesterday);
        if (req.today != null) update.setTodayText(req.today);
        if (req.blockers != null) update.setBlockersText(normalize(req.blockers));

        update = standupUpdateRepository.save(update);
        return toResponse(update);
    }

    public TeamFeedResponse getTeamFeed(Long teamId, LocalDate date, User requester) {
        teamService.assertIsMember(teamId, requester.getId());
        return getTeamFeedInternal(teamId, date);
    }

    /** Used by DigestService's scheduled job, which runs as a system process with no request user. */
    public TeamFeedResponse getTeamFeedInternal(Long teamId, LocalDate date) {
        List<StandupUpdate> updates = standupUpdateRepository.findByTeamIdAndUpdateDate(teamId, date);
        List<UpdateResponse> updateResponses = updates.stream().map(this::toResponse).collect(Collectors.toList());

        Set<Long> submittedUserIds = updates.stream().map(u -> u.getUser().getId()).collect(Collectors.toSet());
        List<String> pending = teamMemberRepository.findByTeamId(teamId).stream()
                .filter(tm -> !submittedUserIds.contains(tm.getUser().getId()))
                .map(tm -> tm.getUser().getName())
                .collect(Collectors.toList());

        List<OverlapWarning> overlaps = detectOverlaps(updates);

        return new TeamFeedResponse(updateResponses, pending, overlaps);
    }

    public List<UpdateResponse> getUserHistory(Long userId, User requester) {
        // A user can view their own history; broader access-control (e.g. manager viewing
        // someone else's history) would be added here once needed.
        if (!userId.equals(requester.getId())) {
            throw new ForbiddenException("You can only view your own standup history");
        }
        return standupUpdateRepository.findByUserIdOrderByUpdateDateDesc(userId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private void assertBeforeCutoff(Long teamId) {
        LocalTime cutoff = teamService.getCutoff(teamId);
        if (LocalDateTime.now().toLocalTime().isAfter(cutoff)) {
            throw new BadRequestException("Today's cutoff (" + cutoff + ") has passed — this will count toward tomorrow's standup");
        }
    }

    /**
     * Very simple keyword-overlap heuristic across "today" text, matching the MVP scope
     * in docs/SRS.md (FR7) — no LLM/semantic matching, just shared significant words.
     */
    private List<OverlapWarning> detectOverlaps(List<StandupUpdate> updates) {
        List<OverlapWarning> warnings = new ArrayList<>();
        for (int i = 0; i < updates.size(); i++) {
            for (int j = i + 1; j < updates.size(); j++) {
                Set<String> wordsA = significantWords(updates.get(i).getTodayText());
                Set<String> wordsB = significantWords(updates.get(j).getTodayText());
                Set<String> shared = new HashSet<>(wordsA);
                shared.retainAll(wordsB);

                if (shared.size() >= 2) {
                    warnings.add(new OverlapWarning(
                            List.of(updates.get(i).getUser().getName(), updates.get(j).getUser().getName()),
                            "Both mention: " + String.join(", ", shared)
                    ));
                }
            }
        }
        return warnings;
    }

    private Set<String> significantWords(String text) {
        if (text == null) return Set.of();
        return Arrays.stream(text.toLowerCase().replaceAll("[^a-z0-9 ]", "").split("\\s+"))
                .filter(w -> w.length() > 3 && !STOPWORDS.contains(w))
                .collect(Collectors.toSet());
    }

    private String normalize(String text) {
        return (text == null || text.trim().isEmpty()) ? null : text.trim();
    }

    private UpdateResponse toResponse(StandupUpdate u) {
        return new UpdateResponse(
                u.getId(), u.getUser().getId(), u.getUser().getName(),
                u.getYesterdayText(), u.getTodayText(), u.getBlockersText(),
                u.isBlocked(), u.getSubmittedAt(), u.getEditedAt()
        );
    }
}
