package com.dsatracker.dto;

public class RunDtos {
    public record Request(Long questionId, String language, String code, String stdin) {}
    public record Created(String token) {}
}
