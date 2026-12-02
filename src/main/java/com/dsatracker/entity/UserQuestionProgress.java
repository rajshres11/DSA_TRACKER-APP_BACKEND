package com.dsatracker.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_question_progress", uniqueConstraints = @UniqueConstraint(columnNames = { "user_id",
        "question_id" }))
public class UserQuestionProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long progressId;
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;
    private Boolean completed = false;
    @Column(nullable = false)
    private boolean creditAwarded = false;
    @Column(columnDefinition = "LONGTEXT")
    private String javaCode;
    @Column(columnDefinition = "LONGTEXT")
    private String cppCode;
    @Column(columnDefinition = "LONGTEXT")
    private String pythonCode;
    private Integer failedAttempts = 0;
    @Column(length = 32)
    private String lastFailureType;
    @Column(length = 8)
    private String lastFailedLanguage;
    private LocalDateTime lastFailedAt;
    private LocalDateTime updatedAt = LocalDateTime.now();

    public UserQuestionProgress() {
    }

    public UserQuestionProgress(User u, Question q) {
        user = u;
        question = q;
    }

    public Long getProgressId() {
        return progressId;
    }

    public User getUser() {
        return user;
    }

    public Question getQuestion() {
        return question;
    }

    public Boolean getCompleted() {
        return completed;
    }

    public boolean isCreditAwarded() {
        return creditAwarded;
    }

    public String getJavaCode() {
        return javaCode;
    }

    public String getCppCode() {
        return cppCode;
    }

    public String getPythonCode() {
        return pythonCode;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public int getFailedAttempts() {
        return failedAttempts == null ? 0 : failedAttempts;
    }

    public String getLastFailureType() {
        return lastFailureType;
    }

    public String getLastFailedLanguage() {
        return lastFailedLanguage;
    }

    public LocalDateTime getLastFailedAt() {
        return lastFailedAt;
    }

    public void recordFailedAttempt(String failureType, String language) {
        failedAttempts = getFailedAttempts() + 1;
        lastFailureType = failureType;
        lastFailedLanguage = language;
        lastFailedAt = LocalDateTime.now();
        updatedAt = lastFailedAt;
    }

    public void setCompleted(Boolean v) {
        completed = v;
        updatedAt = LocalDateTime.now();
    }

    public void setCreditAwarded(boolean value) {
        creditAwarded = value;
        updatedAt = LocalDateTime.now();
    }

    public void setJavaCode(String v) {
        javaCode = v;
        updatedAt = LocalDateTime.now();
    }

    public void setCppCode(String v) {
        cppCode = v;
        updatedAt = LocalDateTime.now();
    }

    public void setPythonCode(String v) {
        pythonCode = v;
        updatedAt = LocalDateTime.now();
    }
}
