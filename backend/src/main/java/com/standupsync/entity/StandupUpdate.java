package com.standupsync.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "standup_updates", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"team_id", "user_id", "update_date"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StandupUpdate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "update_date", nullable = false)
    private LocalDate updateDate;

    @Lob
    @Column(name = "yesterday_text")
    private String yesterdayText;

    @Lob
    @Column(name = "today_text")
    private String todayText;

    @Lob
    @Column(name = "blockers_text")
    private String blockersText;

    @Column(name = "is_blocked", nullable = false)
    private boolean isBlocked = false;

    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;

    @Column(name = "edited_at")
    private LocalDateTime editedAt;

    @PrePersist
    protected void onCreate() {
        this.submittedAt = LocalDateTime.now();
        this.isBlocked = blockersText != null && !blockersText.trim().isEmpty();
    }

    @PreUpdate
    protected void onUpdate() {
        this.editedAt = LocalDateTime.now();
        this.isBlocked = blockersText != null && !blockersText.trim().isEmpty();
    }
}
