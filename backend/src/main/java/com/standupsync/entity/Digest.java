package com.standupsync.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "digests", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"team_id", "digest_date"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Digest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id", nullable = false)
    private Team team;

    @Column(name = "digest_date", nullable = false)
    private LocalDate digestDate;

    @Lob
    @Column(name = "summary_text")
    private String summaryText;

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    @PrePersist
    protected void onCreate() {
        this.generatedAt = LocalDateTime.now();
    }
}
