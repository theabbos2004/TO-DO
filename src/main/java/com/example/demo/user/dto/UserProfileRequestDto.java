package com.example.demo.user.dto;

import jakarta.validation.constraints.Size;

public record UserProfileRequestDto(
        String username,
        @Size(min = 8) String password
) {}
