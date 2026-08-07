package com.example.demo.task.mapper;

import com.example.demo.task.dto.TaskReponseDto;
import com.example.demo.task.entity.TaskEntity;
import com.example.demo.task.enums.TaskStatus;

public final class TaskMapper {
    private TaskMapper() {}

    public static TaskReponseDto toResponseDto(TaskEntity task) {
        return toResponseDto(task, task.getStatus());
    }

    public static TaskReponseDto toResponseDto(TaskEntity task, TaskStatus responseStatus) {
        return new TaskReponseDto(
                task.getId(),
                responseStatus,
                task.getTitle(),
                task.getMessage()
        );
    }
}
