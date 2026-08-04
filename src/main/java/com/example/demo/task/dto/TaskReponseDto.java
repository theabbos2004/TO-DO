package com.example.demo.task.dto;

import com.example.demo.task.enums.TaskStatus;

public record TaskReponseDto(Integer id, TaskStatus status, String title, String message) {}
