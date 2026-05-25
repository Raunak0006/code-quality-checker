package com.codequality.checker.util;

import com.codequality.checker.dto.AnalysisResponse;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class CodeAnalyzer {

    public AnalysisResponse analyze(String language, String code) {
        if (code == null) {
            code = "";
        }

        String cleanedCode = code.trim();
        String[] lines = cleanedCode.split("\\r?\\n");
        int totalLines = lines.length;

        // 1. Calculate Comment Metrics first (needed for Documentation)
        CommentMetrics commentMetrics = calculateCommentMetrics(language, lines);

        // 2. Perform Analysis Categories
        List<String> issues = new ArrayList<>();
        int namingScore = analyzeNaming(language, lines, issues);
        int structureScore = analyzeStructure(language, lines, issues);
        int complexityScore = analyzeComplexity(language, lines, issues);
        int documentationScore = analyzeDocumentation(commentMetrics, cleanedCode, issues);

        int qualityScore = namingScore + structureScore + complexityScore + documentationScore;
        if (qualityScore > 100) {
            qualityScore = 100;
        } else if (qualityScore < 0) {
            qualityScore = 0;
        }

        return AnalysisResponse.builder()
                .language(language.toUpperCase())
                .codeSnippet(code)
                .qualityScore(qualityScore)
                .linesOfCode(totalLines)
                .commentRatio(commentMetrics.ratio)
                .namingScore(namingScore)
                .structureScore(structureScore)
                .complexityScore(complexityScore)
                .documentationScore(documentationScore)
                .issuesFound(issues)
                .submittedAt(LocalDateTime.now())
                .build();
    }

    // ==========================================
    // 1. NAMING SCORE LOGIC (25 points)
    // ==========================================
    private int analyzeNaming(String language, String[] lines, List<String> issues) {
        int score = 25;
        int singleLetterCount = 0;
        int casingViolations = 0;
        int nonConstantAllCaps = 0;

        Pattern pythonVarPattern = Pattern.compile("\\b([a-zA-Z_][a-zA-Z0-9_]*)\\s*=");
        Pattern pythonDefPattern = Pattern.compile("def\\s+([a-zA-Z_][a-zA-Z0-9_]*)\\(");
        Pattern javaJsVarPattern = Pattern.compile("\\b(let|const|var|int|double|float|long|boolean|char|String|List|Map|Set)\\s+([a-zA-Z0-9_]+)\\b");
        Pattern javaJsMethodPattern = Pattern.compile("\\b(public|private|protected|static|function)\\s+([a-zA-Z0-9_<>]+)\\s+([a-zA-Z0-9_]+)\\s*\\(");
        Pattern jsSimpleMethodPattern = Pattern.compile("\\b([a-zA-Z0-9_]+)\\s*\\(.*\\)\\s*\\{");

        for (String line : lines) {
            String trimmed = line.trim();
            // Skip comment lines
            if (isCommentLine(language, trimmed)) {
                continue;
            }

            List<String> foundNames = new ArrayList<>();

            if ("PYTHON".equalsIgnoreCase(language)) {
                Matcher varMatcher = pythonVarPattern.matcher(trimmed);
                while (varMatcher.find()) {
                    foundNames.add(varMatcher.group(1));
                }
                Matcher defMatcher = pythonDefPattern.matcher(trimmed);
                while (defMatcher.find()) {
                    foundNames.add(defMatcher.group(1));
                }
            } else { // JAVA or JAVASCRIPT
                Matcher varMatcher = javaJsVarPattern.matcher(trimmed);
                while (varMatcher.find()) {
                    foundNames.add(varMatcher.group(2));
                }
                Matcher methodMatcher = javaJsMethodPattern.matcher(trimmed);
                while (methodMatcher.find()) {
                    foundNames.add(methodMatcher.group(3));
                }
                Matcher jsMatcher = jsSimpleMethodPattern.matcher(trimmed);
                while (jsMatcher.find()) {
                    foundNames.add(jsMatcher.group(1));
                }
            }

            for (String name : foundNames) {
                // Ignore loop counter variables (i, j, k)
                if (name.length() == 1) {
                    char c = name.charAt(0);
                    if (c != 'i' && c != 'j' && c != 'k') {
                        singleLetterCount++;
                    }
                    continue;
                }

                // Check casing styles
                if ("PYTHON".equalsIgnoreCase(language)) {
                    // Python should be snake_case
                    if (!name.matches("^[a-z_][a-z0-9_]*$")) {
                        // Check if it's an uppercase constant (which is acceptable for uppercase python names)
                        if (name.matches("^[A-Z_][A-Z0-9_]*$")) {
                            // Valid constant
                        } else {
                            casingViolations++;
                        }
                    }
                } else { // JAVA or JAVASCRIPT
                    // Java/JS should be camelCase (variables & methods starting with lowercase)
                    if (name.matches("^[A-Z_][A-Z0-9_]*$")) {
                        // If it is capital, check if it's likely a constant. Local variables shouldn't be ALL_CAPS
                        if (trimmed.contains("static final") || trimmed.contains("const ")) {
                            // Valid constant
                        } else {
                            nonConstantAllCaps++;
                        }
                    } else if (!name.matches("^[a-z][a-zA-Z0-9]*$")) {
                        // Allow Class/Constructor names in JS/Java to start with capital
                        if (Character.isUpperCase(name.charAt(0)) && (trimmed.contains("class ") || trimmed.contains("new "))) {
                            // Valid class definition or instantiation
                        } else {
                            casingViolations++;
                        }
                    }
                }
            }
        }

        if (singleLetterCount > 0) {
            int penalty = singleLetterCount * 5;
            score -= penalty;
            issues.add("Single-letter variable names found (" + singleLetterCount + " occurrences). Avoid variables like 'x', 'y' unless they are loop indices (i, j, k).");
        }

        if (casingViolations > 0) {
            int penalty = casingViolations * 5;
            score -= penalty;
            if ("PYTHON".equalsIgnoreCase(language)) {
                issues.add("Naming conventions violated (" + casingViolations + " occurrences). Python variables and functions should follow snake_case.");
            } else {
                issues.add("Naming conventions violated (" + casingViolations + " occurrences). Java and JavaScript variables and methods should follow camelCase.");
            }
        }

        if (nonConstantAllCaps > 0) {
            int penalty = nonConstantAllCaps * 5;
            score -= penalty;
            issues.add("Non-constant variables defined in ALL_CAPS (" + nonConstantAllCaps + " occurrences). Reserve UPPERCASE for final constants.");
        }

        return Math.max(0, score);
    }

    // ==========================================
    // 2. STRUCTURE SCORE LOGIC (25 points)
    // ==========================================
    private int analyzeStructure(String language, String[] lines, List<String> issues) {
        int score = 25;
        int longMethods = 0;
        int deepNesting = 0;
        int excessiveParams = 0;
        boolean hasTryCatch = false;

        // Method length detection
        int currentMethodLines = 0;
        boolean inMethod = false;
        int indentLevel = 0;

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty() || isCommentLine(language, trimmed)) {
                continue;
            }

            // Check for try-catch blocks
            if (trimmed.contains("try") && (trimmed.contains("{") || "PYTHON".equalsIgnoreCase(language))) {
                hasTryCatch = true;
            }

            // Nesting checks
            // Count nesting indentation level
            int leadingSpaces = line.length() - line.stripLeading().length();
            int currentLineNesting = leadingSpaces / 4; // Assuming 4 space indentation
            if (line.contains("\t")) {
                currentLineNesting = (int) line.chars().filter(ch -> ch == '\t').count();
            }

            if (currentLineNesting >= 4) { // More than 3 levels (level 4+)
                deepNesting++;
            }

            // Parameter checks
            // Find method declarations with more than 5 params
            if (trimmed.contains("(") && trimmed.contains(")")) {
                int openParen = trimmed.indexOf("(");
                int closeParen = trimmed.indexOf(")");
                if (closeParen > openParen) {
                    String paramsSection = trimmed.substring(openParen + 1, closeParen);
                    String[] params = paramsSection.split(",");
                    if (params.length > 5 && (trimmed.contains("public") || trimmed.contains("private") || trimmed.contains("function") || trimmed.startsWith("def "))) {
                        excessiveParams++;
                    }
                }
            }

            // Method length estimation
            if ("PYTHON".equalsIgnoreCase(language)) {
                if (trimmed.startsWith("def ")) {
                    if (inMethod) {
                        if (currentMethodLines > 20) {
                            longMethods++;
                        }
                    }
                    inMethod = true;
                    currentMethodLines = 0;
                } else if (inMethod) {
                    // If indentation goes back to 0, Python method ended
                    if (leadingSpaces == 0 && !trimmed.startsWith("def ") && !trimmed.startsWith("class ") && !trimmed.startsWith("@")) {
                        inMethod = false;
                        if (currentMethodLines > 20) {
                            longMethods++;
                        }
                    } else {
                        currentMethodLines++;
                    }
                }
            } else { // JAVA or JAVASCRIPT
                if (trimmed.contains("{")) {
                    indentLevel++;
                    // Basic method start detection
                    if (indentLevel == 2 && (trimmed.contains("public") || trimmed.contains("private") || trimmed.contains("function") || trimmed.contains("protected"))) {
                        inMethod = true;
                        currentMethodLines = 0;
                    }
                }
                if (inMethod) {
                    currentMethodLines++;
                }
                if (trimmed.contains("}")) {
                    indentLevel--;
                    if (indentLevel <= 1 && inMethod) {
                        inMethod = false;
                        if (currentMethodLines > 20) {
                            longMethods++;
                        }
                    }
                }
            }
        }

        // Catch tail method in Python
        if ("PYTHON".equalsIgnoreCase(language) && inMethod && currentMethodLines > 20) {
            longMethods++;
        }

        if (longMethods > 0) {
            score -= (longMethods * 5);
            issues.add("Method length exceeds ideal 20 lines (" + longMethods + " occurrence(s)). Keep methods cohesive and single-purpose.");
        }

        if (deepNesting > 0) {
            score -= 5;
            issues.add("Deeply nested blocks found (exceeds 3 levels of indentation). Refactor nesting into helper methods or guard clauses.");
        }

        if (excessiveParams > 0) {
            score -= 5;
            issues.add("Methods found with more than 5 parameters (" + excessiveParams + " occurrence(s)). Reduce parameters using an object parameter wrapper.");
        }

        if (hasTryCatch) {
            score += 5; // Reward robust error handling
        } else {
            issues.add("No try-catch or exception handling blocks detected. Incorporate try-catch blocks to increase resilience.");
        }

        return Math.min(25, Math.max(0, score));
    }

    // ==========================================
    // 3. COMPLEXITY SCORE LOGIC (25 points)
    // ==========================================
    private int analyzeComplexity(String language, String[] lines, List<String> issues) {
        int score = 25;
        int complexityCount = 0;

        Pattern javaJsComplexity = Pattern.compile("\\b(if|else|for|while|switch|catch)\\b");
        Pattern pythonComplexity = Pattern.compile("\\b(if|elif|else|for|while|except)\\b");

        for (String line : lines) {
            String trimmed = line.trim();
            if (isCommentLine(language, trimmed)) {
                continue;
            }

            Matcher matcher;
            if ("PYTHON".equalsIgnoreCase(language)) {
                matcher = pythonComplexity.matcher(trimmed);
            } else {
                matcher = javaJsComplexity.matcher(trimmed);
            }

            while (matcher.find()) {
                complexityCount++;
            }
        }

        // Subtract 2 points per complexity indicator
        int penalty = complexityCount * 2;
        score -= penalty;

        if (complexityCount > 10) {
            issues.add("High cyclomatic complexity count: " + complexityCount + ". Count exceeds safe limit (10). Simplify control logic.");
        }

        return Math.max(0, score);
    }

    // ==========================================
    // 4. DOCUMENTATION SCORE LOGIC (25 points)
    // ==========================================
    private int analyzeDocumentation(CommentMetrics metrics, String fullCode, List<String> issues) {
        int score = 0;

        // Comment Ratio check
        if (metrics.ratio >= 10.0 && metrics.ratio <= 30.0) {
            score += 15; // Full marks for ratio
        } else if (metrics.ratio >= 5.0 && metrics.ratio < 10.0) {
            // Partial marks
            score += 8;
            issues.add("Moderate comment ratio (" + String.format("%.1f", metrics.ratio) + "%). Aim for the optimal 10% - 30% range.");
        } else if (metrics.ratio > 30.0) {
            score += 10; // Penalize slightly for over-documentation
            issues.add("High comment ratio (" + String.format("%.1f", metrics.ratio) + "%). Clean self-documenting code is preferred over excessive comments.");
        } else {
            issues.add("Low comment ratio (" + String.format("%.1f", metrics.ratio) + "%). Code requires at least 5% comment coverage to prevent zero marks.");
        }

        // Javadoc style comment check
        if (fullCode.contains("/**") && fullCode.contains("*/")) {
            score += 5;
        } else {
            issues.add("No Javadoc or structured header documentation found. Add docstrings to explain class/method behaviors.");
        }

        // TODO/FIXME annotations check (shows forward-planning)
        if (fullCode.contains("TODO") || fullCode.contains("FIXME")) {
            score += 5;
        }

        return Math.min(25, score);
    }

    // ==========================================
    // Helper Comment Metrics calculation
    // ==========================================
    private CommentMetrics calculateCommentMetrics(String language, String[] lines) {
        int totalLines = lines.length;
        if (totalLines == 0) {
            return new CommentMetrics(0, 0.0);
        }

        int commentLines = 0;
        boolean inBlockComment = false;

        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) {
                continue;
            }

            if ("PYTHON".equalsIgnoreCase(language)) {
                if (trimmed.startsWith("#")) {
                    commentLines++;
                } else if (trimmed.contains("'''") || trimmed.contains("\"\"\"")) {
                    commentLines++;
                    // Toggle block comment
                    inBlockComment = !inBlockComment;
                } else if (inBlockComment) {
                    commentLines++;
                }
            } else { // JAVA or JAVASCRIPT
                if (trimmed.startsWith("//")) {
                    commentLines++;
                } else if (trimmed.startsWith("/*")) {
                    commentLines++;
                    if (!trimmed.contains("*/")) {
                        inBlockComment = true;
                    }
                } else if (trimmed.endsWith("*/")) {
                    commentLines++;
                    inBlockComment = false;
                } else if (inBlockComment || trimmed.startsWith("*")) {
                    commentLines++;
                }
            }
        }

        double ratio = ((double) commentLines / totalLines) * 100.0;
        return new CommentMetrics(commentLines, ratio);
    }

    private boolean isCommentLine(String language, String trimmed) {
        if ("PYTHON".equalsIgnoreCase(language)) {
            return trimmed.startsWith("#") || trimmed.startsWith("'''") || trimmed.startsWith("\"\"\"");
        } else {
            return trimmed.startsWith("//") || trimmed.startsWith("/*") || trimmed.startsWith("*");
        }
    }

    private static class CommentMetrics {
        int count;
        double ratio;

        CommentMetrics(int count, double ratio) {
            this.count = count;
            this.ratio = ratio;
        }
    }
}
