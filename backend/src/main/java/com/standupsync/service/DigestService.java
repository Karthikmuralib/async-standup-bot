package com.standupsync.service;

import com.standupsync.dto.DigestDtos.DigestResponse;
import com.standupsync.dto.StandupDtos.TeamFeedResponse;
import com.standupsync.dto.StandupDtos.UpdateResponse;
import com.standupsync.entity.Digest;
import com.standupsync.entity.Team;
import com.standupsync.exception.NotFoundException;
import com.standupsync.repository.DigestRepository;
import com.standupsync.repository.TeamRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

/**
 * Generates each team's daily digest shortly after its configured cutoff time
 * (FR8 in docs/SRS.md), and emails it to the team admin.
 *
 * NOTE: this scheduler compares server-local time against each team's stored
 * cutoff. A production version would also account for the team's stored
 * timezone explicitly (e.g. via java.time.ZoneId) rather than assuming the
 * server and team share a timezone — flagged here as a known MVP simplification.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class DigestService {

    private final TeamRepository teamRepository;
    private final DigestRepository digestRepository;
    private final StandupService standupService;
    private final EmailService emailService;

    @Scheduled(fixedRate = 5 * 60 * 1000) // every 5 minutes
    public void generateDueDigests() {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        String todayCode = today.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH).toUpperCase();

        for (Team team : teamRepository.findAll()) {
            boolean isStandupDay = List.of(team.getStandupDays().split(",")).contains(todayCode);
            boolean pastCutoff = now.isAfter(team.getStandupCutoffTime());
            boolean alreadyGenerated = digestRepository.findByTeamIdAndDigestDate(team.getId(), today).isPresent();

            if (isStandupDay && pastCutoff && !alreadyGenerated) {
                generateDigestFor(team, today);
            }
        }
    }

    @Transactional
    private void generateDigestFor(Team team, LocalDate date) {
        TeamFeedResponse feed = standupService.getTeamFeedInternal(team.getId(), date);
        String summary = buildSummaryText(team, feed);

        Digest digest = new Digest();
        digest.setTeam(team);
        digest.setDigestDate(date);
        digest.setSummaryText(summary);
        digestRepository.save(digest);

        log.info("Generated digest for team {} on {}", team.getId(), date);
        sendDigestEmailAfterCommit(team.getAdmin().getEmail(), team.getName(), summary);
    }

    private void sendDigestEmailAfterCommit(String adminEmail, String teamName, String summary) {
        try {
            emailService.sendDigestEmail(adminEmail, teamName, summary);
        } catch (Exception e) {
            log.error("Failed to send digest email for team {}", teamName, e);
        }
    }

    public DigestResponse getDigest(Long teamId, LocalDate date) {
        Digest digest = digestRepository.findByTeamIdAndDigestDate(teamId, date)
                .orElseThrow(() -> new NotFoundException("No digest generated yet for this date"));
        return new DigestResponse(digest.getId(), digest.getDigestDate().toString(),
                digest.getSummaryText(), digest.getGeneratedAt());
    }

    private String buildSummaryText(Team team, TeamFeedResponse feed) {
        StringBuilder sb = new StringBuilder();
        sb.append(team.getName()).append(" — Standup Digest\n\n");
        sb.append("Submitted: ").append(feed.updates.size())
          .append(" | Pending: ").append(feed.pendingMemberNames.size())
          .append(" | Blockers: ").append(feed.updates.stream().filter(u -> u.isBlocked).count())
          .append("\n\n");

        for (UpdateResponse u : feed.updates) {
            sb.append("- ").append(u.userName).append("\n");
            sb.append("  Yesterday: ").append(u.yesterday).append("\n");
            sb.append("  Today: ").append(u.today).append("\n");
            if (u.isBlocked) sb.append("  BLOCKER: ").append(u.blockers).append("\n");
            sb.append("\n");
        }

        if (!feed.pendingMemberNames.isEmpty()) {
            sb.append("Not yet submitted: ").append(String.join(", ", feed.pendingMemberNames)).append("\n");
        }
        if (!feed.overlapWarnings.isEmpty()) {
            sb.append("\nPossible overlaps:\n");
            feed.overlapWarnings.forEach(w ->
                    sb.append("- ").append(String.join(" & ", w.memberNames)).append(": ").append(w.reason).append("\n"));
        }

        return sb.toString();
    }
}
