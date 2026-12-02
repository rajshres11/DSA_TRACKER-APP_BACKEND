package com.dsatracker.controller;

import com.dsatracker.entity.*;
import com.dsatracker.repository.*;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.*;

// Lives under /api/admin/** so SecurityConfig already restricts it to ROLE_ADMIN.
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {
    public record UserSummary(Long userId, String name, String email, String role,
                              LocalDateTime createdAt, long completedCount, long attemptedCount) {}
    public record UserProgress(Long questionId, String questionTitle, Long topicId, String topicTitle,
                               Boolean completed, String javaCode, String cppCode, String pythonCode,
                               LocalDateTime updatedAt) {}

    private final UserRepository users;
    private final ProgressRepository progress;

    public AdminUserController(UserRepository users, ProgressRepository progress) {
        this.users = users;
        this.progress = progress;
    }

    @GetMapping
    public List<UserSummary> all() {
        return users.findAll().stream().map(u -> {
            List<UserQuestionProgress> rows = progress.findByUserUserId(u.getUserId());
            long done = rows.stream().filter(r -> Boolean.TRUE.equals(r.getCompleted())).count();
            return new UserSummary(u.getUserId(), u.getName(), u.getEmail(), u.getRole().name(),
                    u.getCreatedAt(), done, rows.size());
        }).toList();
    }

    @GetMapping("/{userId}/progress")
    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public List<UserProgress> progress(@PathVariable Long userId) {
        return progress.findByUserUserId(userId).stream().map(r -> {
            Question q = r.getQuestion();
            return new UserProgress(q.getQuestionId(), q.getTitle(), q.getTopic().getTopicId(),
                    q.getTopic().getTitle(), r.getCompleted(), r.getJavaCode(), r.getCppCode(), r.getPythonCode(),
                    r.getUpdatedAt());
        }).toList();
    }
}
