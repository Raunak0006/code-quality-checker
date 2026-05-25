package com.codequality.checker.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "submissions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 20)
    private String language;

    @Column(name = "code_snippet", nullable = false, columnDefinition = "TEXT")
    private String codeSnippet;

    @Column(name = "quality_score", nullable = false)
    private Integer qualityScore;

    @Column(name = "lines_of_code", nullable = false)
    private Integer linesOfCode;

    @Column(name = "comment_ratio", nullable = false)
    private Double commentRatio;

    @Column(name = "naming_score", nullable = false)
    private Integer namingScore;

    @Column(name = "structure_score", nullable = false)
    private Integer structureScore;

    @Column(name = "complexity_score", nullable = false)
    private Integer complexityScore;

    @Column(name = "documentation_score", nullable = false)
    private Integer documentationScore;

    @Column(name = "issues_found", columnDefinition = "TEXT")
    private String issuesFound;

    @Column(name = "submitted_at", nullable = false, updatable = false)
    private LocalDateTime submittedAt;

    @PrePersist
    protected void onSubmit() {
        this.submittedAt = LocalDateTime.now();
    }
}
