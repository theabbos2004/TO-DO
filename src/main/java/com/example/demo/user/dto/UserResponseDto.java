package com.example.demo.user.dto;

import com.example.demo.task.dto.TaskReponseDto;
import com.example.demo.user.enums.UserRole;

import java.util.List;

public record UserResponseDto(Integer id, String username, UserRole role, List<TaskReponseDto> tasks) {}
