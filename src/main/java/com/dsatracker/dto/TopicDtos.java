package com.dsatracker.dto;

public class TopicDtos {
    public record Request(String title, String description, Integer sequenceNumber) {
    }

    public record Response(Long topicId, String title, String description, Integer sequenceNumber) {
    }
}
