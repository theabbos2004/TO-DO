package com.example.demo.task.service;

import com.example.demo.task.dto.TaskDto;
import com.example.demo.task.entity.TaskEntity;
import com.example.demo.task.repository.TaskRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TaskService {
    final TaskRepository taskRepository;
    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public TaskDto createTask(TaskEntity task) {
        TaskEntity savedTask = taskRepository.save(task);
        return new TaskDto(
                savedTask.getStatus(),
                savedTask.getTitle(),
                savedTask.getMessage()
        );
    }

    public List<TaskDto> getTask() {
        return taskRepository.findAll()
                .stream()
                .map(task->new TaskDto(
                        task.getId(),
                        task.getStatus(),
                        task.getTitle(),
                        task.getMessage()
                ))
                .toList();
    }

    public TaskDto updateTask(int id, TaskEntity taskEntity) {
        TaskEntity existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Task not found: " + id
                ));

        existingTask.setStatus(taskEntity.getStatus());
        existingTask.setTitle(taskEntity.getTitle());
        existingTask.setMessage(taskEntity.getMessage());

        TaskEntity updatedTask = taskRepository.save(existingTask);
        return new TaskDto(
                updatedTask.getId(),
                updatedTask.getStatus(),
                updatedTask.getTitle(),
                updatedTask.getMessage()
        );
    }

    public TaskDto deleteTask(int id) {
        TaskEntity existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Task not found: " + id
                ));

        taskRepository.delete(existingTask);
        return new TaskDto(
                existingTask.getId(),
                existingTask.getStatus(),
                existingTask.getTitle(),
                existingTask.getMessage()
        );
    }
}
