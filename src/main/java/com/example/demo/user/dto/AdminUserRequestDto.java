package com.example.demo.user.dto;

import com.example.demo.user.enums.UserRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AdminUserRequestDto(
        @NotBlank String username,
        @NotBlank @Size(min = 8) String password,
        @NotNull UserRole role
) {}
