package com.dsatracker.dto;

public class ProgressDtos {
    public record CodeRequest(String language, String code) {
    }

    public record CompletionRequest(Boolean completed) {
    }

    public record FailedAttemptRequest(String language, String failureType) {
    }

    public record Response(Long questionId, String questionTitle, Boolean completed, String javaCode, String cppCode,
            String pythonCode,
            int failedAttempts, String lastFailureType, String lastFailedLanguage,
            java.time.LocalDateTime lastFailedAt) {
    }

    public record CreditSummary(long userCredits, long communityCredits, long milestoneCredits,
            boolean communityMilestoneReached) {
    }
}
