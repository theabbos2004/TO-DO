package com.example.demo.user.dto;

import com.example.demo.user.enums.UserRole;

public record UserDto(Integer id, String username, UserRole role) {}

