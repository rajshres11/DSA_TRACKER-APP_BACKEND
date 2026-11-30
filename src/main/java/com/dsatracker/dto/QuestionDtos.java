package com.dsatracker.dto;

public class QuestionDtos {
    public record Request(String title, String problemStatement, String videoUrl, Integer sequenceNumber,
            Long topicId, String methodName, String javaMethodSignature, String cppMethodSignature,
            String javaHiddenMain, String cppHiddenMain) {
    }

    public record Response(Long questionId, String title, String problemStatement, String videoUrl,
            Integer sequenceNumber, Long topicId, String topicTitle, String methodName,
            String javaMethodSignature, String cppMethodSignature, boolean runnerConfigured) {
    }

    public record AdminResponse(Long questionId, String title, String problemStatement, String videoUrl,
            Integer sequenceNumber, Long topicId, String topicTitle, String methodName,
            String javaMethodSignature, String cppMethodSignature, String javaHiddenMain,
            String cppHiddenMain, boolean runnerConfigured) {
    }
}
