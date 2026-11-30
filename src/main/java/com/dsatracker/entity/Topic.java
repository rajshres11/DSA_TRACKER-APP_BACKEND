package com.dsatracker.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "topics")
public class Topic {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long topicId;
    @Column(nullable = false, unique = true)
    private String title;
    @Column(length = 2000)
    private String description;
    private Integer sequenceNumber;
    private LocalDateTime createdAt = LocalDateTime.now();

    public Topic() {
    }

    public Topic(String title, String description, Integer sequenceNumber) {
        this.title = title;
        this.description = description;
        this.sequenceNumber = sequenceNumber;
    }

    public Long getTopicId() {
        return topicId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Integer getSequenceNumber() {
        return sequenceNumber;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setTitle(String v) {
        title = v;
    }

    public void setDescription(String v) {
        description = v;
    }

    public void setSequenceNumber(Integer v) {
        sequenceNumber = v;
    }
}
