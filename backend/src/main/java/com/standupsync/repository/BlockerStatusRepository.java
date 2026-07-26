package com.standupsync.repository;

import com.standupsync.entity.BlockerStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BlockerStatusRepository extends JpaRepository<BlockerStatus, Long> {
    Optional<BlockerStatus> findByStandupUpdateId(Long standupUpdateId);
}
