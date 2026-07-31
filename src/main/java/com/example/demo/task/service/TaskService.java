package com.example.demo.task.service;

import com.example.demo.task.dto.TaskDto;
import com.example.demo.task.entity.TaskEntity;
import com.example.demo.task.repository.TaskRepository;
import org.springframework.stereotype.Service;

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
        boolean task = taskRepository.existsById(id);
        if(task){
            taskRepository.save(taskEntity);
            return new TaskDto(
                    taskEntity.getId(),
                    taskEntity.getStatus(),
                    taskEntity.getTitle(),
                    taskEntity.getMessage()
            );
        }
        else {
            return new TaskDto(
                    taskEntity.getId(),
                    taskEntity.getStatus(),
                    taskEntity.getTitle(),
                    taskEntity.getMessage()
            );
        }
    }
}
