package com.dsatracker.controller;

import com.dsatracker.dto.ProgressDtos.*;
import com.dsatracker.service.ProgressService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/progress")
public class ProgressController {
    private final ProgressService service;

    public ProgressController(ProgressService s) {
        service = s;
    }

    @GetMapping
    public List<Response> all(Authentication a) {
        return service.all(a.getName());
    }

    @GetMapping("/credits")
    public CreditSummary credits(Authentication a) {
        return service.credits(a.getName());
    }

    @GetMapping("/question/{questionId}")
    public Response one(@PathVariable Long questionId, Authentication a) {
        return service.one(questionId, a.getName());
    }

    @PutMapping("/question/{questionId}/code")
    public Response code(@PathVariable Long questionId, @RequestBody CodeRequest r, Authentication a) {
        return service.saveCode(questionId, r, a.getName());
    }

    @PostMapping("/question/{questionId}/failed-attempt")
    public Response failedAttempt(@PathVariable Long questionId, @RequestBody FailedAttemptRequest r,
            Authentication a) {
        return service.recordFailedAttempt(questionId, r, a.getName());
    }

    @PatchMapping("/question/{questionId}/complete")
    public Response complete(@PathVariable Long questionId, @RequestBody CompletionRequest r, Authentication a) {
        return service.completion(questionId, r, a.getName());
    }

    @GetMapping("/topic/{topicId}")
    public List<Response> topic(@PathVariable Long topicId, Authentication a) {
        return service.topic(topicId, a.getName());
    }
}
