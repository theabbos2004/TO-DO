package com.example.demo.user.entity;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

public record ErrorEntity(
        int status,
        String error,
        String message,
        LocalDateTime timestamp
) {
    public ErrorEntity(HttpStatus status, String error, String message) {
        this(status.value(), error, message, LocalDateTime.now().withNano(0));
    }
}
