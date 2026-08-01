package com.example.demo.task.dto;


public record TaskRequestDto(
        String status,
        String title,
        String message,
        Integer userId
) {}