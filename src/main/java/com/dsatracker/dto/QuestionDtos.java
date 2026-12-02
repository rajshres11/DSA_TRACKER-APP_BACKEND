package com.dsatracker.dto;

public class QuestionDtos {
    public record Request(String title, String problemStatement, String videoUrl, Integer sequenceNumber,
            Long topicId, String methodName, String javaMethodSignature, String cppMethodSignature,
            String pythonMethodSignature, String javaHiddenMain, String cppHiddenMain, String pythonHiddenMain) {
    }

    public record Response(Long questionId, String title, String problemStatement, String videoUrl,
            Integer sequenceNumber, Long topicId, String topicTitle, String methodName,
            String javaMethodSignature, String cppMethodSignature, String pythonMethodSignature,
            boolean runnerConfigured, boolean javaRunnerConfigured, boolean cppRunnerConfigured,
            boolean pythonRunnerConfigured) {
    }

    public record AdminResponse(Long questionId, String title, String problemStatement, String videoUrl,
            Integer sequenceNumber, Long topicId, String topicTitle, String methodName,
            String javaMethodSignature, String cppMethodSignature, String javaHiddenMain,
            String cppHiddenMain, String pythonMethodSignature, String pythonHiddenMain,
            boolean runnerConfigured, boolean javaRunnerConfigured, boolean cppRunnerConfigured,
            boolean pythonRunnerConfigured) {
    }
}
