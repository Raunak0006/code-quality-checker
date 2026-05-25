package com.codequality.checker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CodeSubmissionRequest {

    @NotBlank(message = "Language cannot be blank")
    @Pattern(regexp = "^(?i)(JAVA|PYTHON|JAVASCRIPT)$", message = "Language must be either JAVA, PYTHON, or JAVASCRIPT")
    private String language;

    @NotBlank(message = "Code snippet cannot be blank")
    private String codeSnippet;
}
