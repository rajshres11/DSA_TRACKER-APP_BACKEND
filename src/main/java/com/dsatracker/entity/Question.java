package com.dsatracker.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "questions")
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long questionId;
    @Column(nullable = false)
    private String title;
    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String problemStatement;
    private String videoUrl;
    private Integer sequenceNumber;
    @Column(length = 128)
    private String methodName;
    @Column(length = 1000)
    private String javaMethodSignature;
    @Column(length = 1000)
    private String cppMethodSignature;
    @Column(length = 1000)
    private String pythonMethodSignature;
    @Column(columnDefinition = "LONGTEXT")
    private String javaHiddenMain;
    @Column(columnDefinition = "LONGTEXT")
    private String cppHiddenMain;
    @Column(columnDefinition = "LONGTEXT")
    private String pythonHiddenMain;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "topic_id", nullable = false)
    private Topic topic;
    private LocalDateTime createdAt = LocalDateTime.now();

    public Question() {
    }

    public Question(String title, String problemStatement, String videoUrl, Integer sequenceNumber, Topic topic) {
        this.title = title;
        this.problemStatement = problemStatement;
        this.videoUrl = videoUrl;
        this.sequenceNumber = sequenceNumber;
        this.topic = topic;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public String getTitle() {
        return title;
    }

    public String getProblemStatement() {
        return problemStatement;
    }

    public String getVideoUrl() {
        return videoUrl;
    }

    public Integer getSequenceNumber() {
        return sequenceNumber;
    }

    public String getMethodName() { return methodName; }
    public String getJavaMethodSignature() { return javaMethodSignature; }
    public String getCppMethodSignature() { return cppMethodSignature; }
    public String getPythonMethodSignature() { return pythonMethodSignature; }
    public String getJavaHiddenMain() { return javaHiddenMain; }
    public String getCppHiddenMain() { return cppHiddenMain; }
    public String getPythonHiddenMain() { return pythonHiddenMain; }

    public Topic getTopic() {
        return topic;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setTitle(String v) {
        title = v;
    }

    public void setProblemStatement(String v) {
        problemStatement = v;
    }

    public void setVideoUrl(String v) {
        videoUrl = v;
    }

    public void setSequenceNumber(Integer v) {
        sequenceNumber = v;
    }

    public void setMethodName(String v) { methodName = v; }
    public void setJavaMethodSignature(String v) { javaMethodSignature = v; }
    public void setCppMethodSignature(String v) { cppMethodSignature = v; }
    public void setPythonMethodSignature(String v) { pythonMethodSignature = v; }
    public void setJavaHiddenMain(String v) { javaHiddenMain = v; }
    public void setCppHiddenMain(String v) { cppHiddenMain = v; }
    public void setPythonHiddenMain(String v) { pythonHiddenMain = v; }

    public void setTopic(Topic v) {
        topic = v;
    }
}
