package com.codequality.checker.service.impl;

import com.codequality.checker.dto.AnalysisResponse;
import com.codequality.checker.service.CodeAnalysisService;
import com.codequality.checker.util.CodeAnalyzer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CodeAnalysisServiceImpl implements CodeAnalysisService {

    private final CodeAnalyzer codeAnalyzer;

    @Override
    public AnalysisResponse analyzeCode(String language, String codeSnippet) {
        return codeAnalyzer.analyze(language, codeSnippet);
    }
}
