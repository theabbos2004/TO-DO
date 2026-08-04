package com.example.demo.user.dto;

import com.example.demo.task.dto.TaskReponseDto;

import java.util.List;

public record UserResponseDto(Integer id, String username, List<TaskReponseDto> tasks) {}
