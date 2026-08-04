package com.example.demo.task.service;

import com.example.demo.task.dto.TaskReponseDto;
import com.example.demo.task.dto.TaskRequestDto;
import com.example.demo.task.entity.TaskEntity;
import com.example.demo.task.enums.TaskStatus;
import com.example.demo.task.repository.TaskRepository;
import com.example.demo.user.entity.UserEntity;
import com.example.demo.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
public class TaskService {
    final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public TaskReponseDto createTask(TaskRequestDto request) {
        UserEntity user= userRepository.findById(request.userId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found: " + request.userId()
                ));
        TaskEntity task = new TaskEntity();
        task.setStatus(request.status());
        task.setTitle(request.title());
        task.setMessage(request.message());
        task.setUser(user);

        TaskEntity savedTask = taskRepository.save(task);

        return new TaskReponseDto(
                savedTask.getId(),
                savedTask.getStatus(),
                savedTask.getTitle(),
                savedTask.getMessage()
        );
    }

    public TaskReponseDto updateTask(int id, TaskRequestDto task) {
        TaskEntity existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Task not found: " + id
                ));

        existingTask.setStatus(task.status() == null ? existingTask.getStatus() : task.status());
        existingTask.setTitle(task.title() == null ? existingTask.getTitle() : task.title());
        existingTask.setMessage(task.message()==null ? existingTask.getMessage() : task.message());

        TaskEntity updatedTask = taskRepository.save(existingTask);
        return new TaskReponseDto(
                updatedTask.getId(),
                updatedTask.getStatus(),
                updatedTask.getTitle(),
                updatedTask.getMessage()
        );
    }

    public TaskReponseDto deleteTask(int id) {
        TaskEntity existingTask = taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Task not found: " + id
                ));

        taskRepository.delete(existingTask);
        return new TaskReponseDto(
                existingTask.getId(),
                TaskStatus.DELETED,
                existingTask.getTitle(),
                existingTask.getMessage()
        );
    }
}
