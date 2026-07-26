package com.standupsync.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "teams")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id", nullable = false)
    private User admin;

    @Column(name = "standup_cutoff_time", nullable = false)
    private LocalTime standupCutoffTime = LocalTime.of(10, 30);

    @Column(nullable = false)
    private String timezone = "IST";

    /** Comma-separated day codes, e.g. "MON,TUE,WED,THU,FRI" */
    @Column(name = "standup_days", nullable = false)
    private String standupDays = "MON,TUE,WED,THU,FRI";

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
