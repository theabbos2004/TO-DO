package com.example.demo.task.dto;


import com.example.demo.task.enums.TaskStatus;

public record TaskRequestDto(
        TaskStatus status,
        String title,
        String message,
        Integer userId
) {}