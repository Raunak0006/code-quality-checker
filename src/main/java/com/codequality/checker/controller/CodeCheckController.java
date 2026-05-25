package com.codequality.checker.controller;

import com.codequality.checker.dto.ApiResponse;
import com.codequality.checker.dto.AnalysisResponse;
import com.codequality.checker.dto.CodeSubmissionRequest;
import com.codequality.checker.model.User;
import com.codequality.checker.service.SubmissionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/code")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class CodeCheckController {

    private final SubmissionService submissionService;

    @PostMapping("/check")
    public ResponseEntity<ApiResponse<AnalysisResponse>> checkCode(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CodeSubmissionRequest request) {
        
        AnalysisResponse response = submissionService.saveSubmission(user, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success("Code quality analysis complete", response)
        );
    }

    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<AnalysisResponse>>> getHistory(@AuthenticationPrincipal User user) {
        List<AnalysisResponse> history = submissionService.getHistory(user);
        return ResponseEntity.ok(
                ApiResponse.success("Submission history retrieved successfully", history)
        );
    }

    @GetMapping("/history/{id}")
    public ResponseEntity<ApiResponse<AnalysisResponse>> getSubmissionDetails(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        
        try {
            AnalysisResponse details = submissionService.getSubmissionDetails(id, user);
            return ResponseEntity.ok(
                    ApiResponse.success("Submission details retrieved successfully", details)
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    ApiResponse.error(e.getMessage())
            );
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats(@AuthenticationPrincipal User user) {
        Map<String, Object> stats = submissionService.getStats(user);
        return ResponseEntity.ok(
                ApiResponse.success("Statistics retrieved successfully", stats)
        );
    }

    @DeleteMapping("/history/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteSubmission(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        
        try {
            submissionService.deleteSubmission(id, user);
            return ResponseEntity.ok(
                    ApiResponse.success("Submission deleted successfully", null)
            );
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    ApiResponse.error(e.getMessage())
            );
        }
    }
}
