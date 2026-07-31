package com.example.demo.task.service;

import com.example.demo.task.dto.TaskDto;
import com.example.demo.task.entity.TaskEntity;
import com.example.demo.task.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

@Service
public class TaskService {
    final TaskRepository taskRepository;
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public TaskDto createTask(@RequestBody TaskEntity task) {
        taskRepository.save(task);
        return new TaskDto(task.getTitle(),task.getMessage(),task.getStatus());
    }
}
