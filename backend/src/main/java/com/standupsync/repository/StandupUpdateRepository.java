package com.standupsync.repository;

import com.standupsync.entity.StandupUpdate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StandupUpdateRepository extends JpaRepository<StandupUpdate, Long> {
    List<StandupUpdate> findByTeamIdAndUpdateDate(Long teamId, LocalDate updateDate);
    Optional<StandupUpdate> findByTeamIdAndUserIdAndUpdateDate(Long teamId, Long userId, LocalDate updateDate);
    List<StandupUpdate> findByUserIdOrderByUpdateDateDesc(Long userId);
}
