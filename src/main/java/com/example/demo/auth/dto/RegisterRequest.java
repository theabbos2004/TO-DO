package com.example.demo.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "Ism bo'sh bo'lmasligi kerak")
        @Size(max = 100, message = "Ism 100 ta belgidan oshmasligi kerak")
        String name,

        @NotBlank(message = "Email bo'sh bo'lmasligi kerak")
        @Email(message = "Email formati noto'g'ri")
        @Size(max = 255, message = "Email 255 ta belgidan oshmasligi kerak")
        String email,

        @NotBlank(message = "Parol bo'sh bo'lmasligi kerak")
        @Size(min = 8, max = 72, message = "Parol 8 dan 72 tagacha belgidan iborat bo'lishi kerak")
        String password
) {
    public RegisterRequest {
        name = name == null ? null : name.trim();
        email = email == null ? null : email.trim();
    }
}
