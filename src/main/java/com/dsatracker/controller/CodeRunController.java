package com.dsatracker.controller;

import com.dsatracker.dto.RunDtos.Created;
import com.dsatracker.dto.RunDtos.Request;
import com.dsatracker.service.Judge0Service;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/run")
public class CodeRunController {
    private final Judge0Service runner;

    public CodeRunController(Judge0Service runner) {
        this.runner = runner;
    }

    @PostMapping
    public Created submit(@RequestBody Request request) {
        return new Created(runner.submit(request));
    }

    @GetMapping("/{token}")
    public Map<String, Object> result(@PathVariable String token) {
        return runner.result(token);
    }
}
