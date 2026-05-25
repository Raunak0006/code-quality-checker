package com.codequality.checker.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalysisResponse {
    private Long id;
    private String language;
    private String codeSnippet;
    private Integer qualityScore;
    private Integer linesOfCode;
    private Double commentRatio;
    private Integer namingScore;
    private Integer structureScore;
    private Integer complexityScore;
    private Integer documentationScore;
    private List<String> issuesFound;
    private LocalDateTime submittedAt;
}
