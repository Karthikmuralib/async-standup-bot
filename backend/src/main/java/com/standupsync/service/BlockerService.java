package com.standupsync.service;

import com.standupsync.entity.BlockerState;
import com.standupsync.entity.BlockerStatus;
import com.standupsync.entity.StandupUpdate;
import com.standupsync.entity.User;
import com.standupsync.exception.NotFoundException;
import com.standupsync.repository.BlockerStatusRepository;
import com.standupsync.repository.StandupUpdateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BlockerService {

    private final BlockerStatusRepository blockerStatusRepository;
    private final StandupUpdateRepository standupUpdateRepository;
    private final TeamService teamService;

    public void resolve(Long standupUpdateId, User requester) {
        StandupUpdate update = standupUpdateRepository.findById(standupUpdateId)
                .orElseThrow(() -> new NotFoundException("Standup update not found"));

        // Anyone on the team can mark a blocker resolved (e.g. the person who helped unblock it),
        // not just admins — this mirrors how teams actually clear blockers day to day.
        teamService.assertIsMember(update.getTeam().getId(), requester.getId());

        BlockerStatus status = blockerStatusRepository.findByStandupUpdateId(standupUpdateId)
                .orElseGet(() -> {
                    BlockerStatus bs = new BlockerStatus();
                    bs.setStandupUpdate(update);
                    return bs;
                });

        status.setStatus(BlockerState.RESOLVED);
        status.setResolvedBy(requester);
        status.setResolvedAt(LocalDateTime.now());
        blockerStatusRepository.save(status);
    }
}
