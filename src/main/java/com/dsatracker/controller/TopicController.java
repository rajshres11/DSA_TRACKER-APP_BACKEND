package com.dsatracker.controller;

import com.dsatracker.dto.TopicDtos.*;
import com.dsatracker.service.TopicService;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class TopicController {
    private final TopicService service;

    public TopicController(TopicService s) {
        service = s;
    }

    @GetMapping("/topics")
    public List<Response> all() {
        return service.all();
    }

    @GetMapping("/topics/{id}")
    public Response get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping("/admin/topics")
    public Response create(@RequestBody Request r) {
        return service.create(r);
    }

    @PutMapping("/admin/topics/{id}")
    public Response update(@PathVariable Long id, @RequestBody Request r) {
        return service.update(id, r);
    }

    @DeleteMapping("/admin/topics/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
