package com.codequality.checker.service.impl;

import com.codequality.checker.dto.AnalysisResponse;
import com.codequality.checker.dto.CodeSubmissionRequest;
import com.codequality.checker.model.Submission;
import com.codequality.checker.model.User;
import com.codequality.checker.repository.SubmissionRepository;
import com.codequality.checker.service.CodeAnalysisService;
import com.codequality.checker.service.SubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SubmissionServiceImpl implements SubmissionService {

    private final SubmissionRepository submissionRepository;
    private final CodeAnalysisService codeAnalysisService;

    @Override
    @Transactional
    public AnalysisResponse saveSubmission(User user, CodeSubmissionRequest request) {
        // 1. Run static analysis
        AnalysisResponse report = codeAnalysisService.analyzeCode(request.getLanguage(), request.getCodeSnippet());

        // 2. Convert issues list to comma-separated text
        String issuesText = "";
        if (report.getIssuesFound() != null && !report.getIssuesFound().isEmpty()) {
            issuesText = String.join(", ", report.getIssuesFound());
        }

        // 3. Persist submission
        Submission submission = Submission.builder()
                .user(user)
                .language(report.getLanguage())
                .codeSnippet(report.getCodeSnippet())
                .qualityScore(report.getQualityScore())
                .linesOfCode(report.getLinesOfCode())
                .commentRatio(report.getCommentRatio())
                .namingScore(report.getNamingScore())
                .structureScore(report.getStructureScore())
                .complexityScore(report.getComplexityScore())
                .documentationScore(report.getDocumentationScore())
                .issuesFound(issuesText)
                .build();

        submission = submissionRepository.save(submission);

        // 4. Update and return report containing generated database ID
        report.setId(submission.getId());
        return report;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AnalysisResponse> getHistory(User user) {
        List<Submission> submissions = submissionRepository.findByUserOrderBySubmittedAtDesc(user);
        return submissions.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public AnalysisResponse getSubmissionDetails(Long id, User user) {
        Submission submission = submissionRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found or unauthorized"));
        return mapToResponse(submission);
    }

    @Override
    @Transactional
    public void deleteSubmission(Long id, User user) {
        Submission submission = submissionRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found or unauthorized"));
        submissionRepository.delete(submission);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getStats(User user) {
        Object[] results = (Object[]) submissionRepository.getStatsByUser(user)[0];

        long totalSubmissions = (Long) results[0];
        double averageScore = (Double) results[1];
        int bestScore = (Integer) results[2];

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalSubmissions", totalSubmissions);
        // Format to two decimal places
        stats.put("averageScore", Math.round(averageScore * 100.0) / 100.0);
        stats.put("bestScore", bestScore);

        return stats;
    }

    private AnalysisResponse mapToResponse(Submission submission) {
        List<String> issues = new ArrayList<>();
        if (submission.getIssuesFound() != null && !submission.getIssuesFound().trim().isEmpty()) {
            // Split issues securely
            String[] split = submission.getIssuesFound().split(", ");
            for (String issue : split) {
                if (!issue.trim().isEmpty()) {
                    issues.add(issue);
                }
            }
        }

        return AnalysisResponse.builder()
                .id(submission.getId())
                .language(submission.getLanguage())
                .codeSnippet(submission.getCodeSnippet())
                .qualityScore(submission.getQualityScore())
                .linesOfCode(submission.getLinesOfCode())
                .commentRatio(submission.getCommentRatio())
                .namingScore(submission.getNamingScore())
                .structureScore(submission.getStructureScore())
                .complexityScore(submission.getComplexityScore())
                .documentationScore(submission.getDocumentationScore())
                .issuesFound(issues)
                .submittedAt(submission.getSubmittedAt())
                .build();
    }
}
