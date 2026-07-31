package com.example.demo.task.dto;

public record TaskDto( Integer id,String status, String title, String message) {
    public TaskDto(String status, String title, String message) {
        this(null, status, title, message);
    }
}
