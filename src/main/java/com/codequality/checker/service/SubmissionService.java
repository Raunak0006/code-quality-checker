package com.codequality.checker.service;

import com.codequality.checker.dto.AnalysisResponse;
import com.codequality.checker.dto.CodeSubmissionRequest;
import com.codequality.checker.model.User;

import java.util.List;
import java.util.Map;

public interface SubmissionService {
    AnalysisResponse saveSubmission(User user, CodeSubmissionRequest request);
    List<AnalysisResponse> getHistory(User user);
    AnalysisResponse getSubmissionDetails(Long id, User user);
    void deleteSubmission(Long id, User user);
    Map<String, Object> getStats(User user);
}
