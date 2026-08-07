package com.example.demo.user.dto;

public record LoginResponseDto(
        Integer id,
        String username,
        String role,
        String accessToken,
        String tokenType,
        long expiresIn
) {}
