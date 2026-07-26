package com.standupsync.repository;

import com.standupsync.entity.Invite;
import com.standupsync.entity.InviteStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InviteRepository extends JpaRepository<Invite, Long> {
    List<Invite> findByTeamIdOrderByCreatedAtDesc(Long teamId);
    Optional<Invite> findByToken(String token);
    boolean existsByTeamIdAndEmailAndStatus(Long teamId, String email, InviteStatus status);
}
