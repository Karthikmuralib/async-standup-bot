package com.standupsync.repository;

import com.standupsync.entity.Digest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface DigestRepository extends JpaRepository<Digest, Long> {
    Optional<Digest> findByTeamIdAndDigestDate(Long teamId, LocalDate digestDate);
}
