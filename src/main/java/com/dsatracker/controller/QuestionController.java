package com.dsatracker.controller;

import com.dsatracker.dto.QuestionDtos.*;
import com.dsatracker.service.QuestionService;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class QuestionController {
    private final QuestionService service;

    public QuestionController(QuestionService s) {
        service = s;
    }

    @GetMapping("/topics/{topicId}/questions")
    public List<Response> byTopic(@PathVariable Long topicId) {
        return service.byTopic(topicId);
    }

    @GetMapping("/admin/topics/{topicId}/questions")
    public List<AdminResponse> adminByTopic(@PathVariable Long topicId) {
        return service.adminByTopic(topicId);
    }

    @GetMapping("/questions/{id}")
    public Response get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping("/admin/questions")
    public Response create(@RequestBody Request r) {
        return service.create(r);
    }

    @PutMapping("/admin/questions/{id}")
    public Response update(@PathVariable Long id, @RequestBody Request r) {
        return service.update(id, r);
    }

    @DeleteMapping("/admin/questions/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
