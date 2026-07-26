package com.standupsync.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "blocker_status")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BlockerStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "standup_update_id", nullable = false, unique = true)
    private StandupUpdate standupUpdate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BlockerState status = BlockerState.OPEN;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resolved_by")
    private User resolvedBy;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;
}
