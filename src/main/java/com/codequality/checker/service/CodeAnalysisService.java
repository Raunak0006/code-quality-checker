package com.codequality.checker.service;

import com.codequality.checker.dto.AnalysisResponse;

public interface CodeAnalysisService {
    AnalysisResponse analyzeCode(String language, String codeSnippet);
}
