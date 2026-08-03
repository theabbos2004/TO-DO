package com.example.demo.task.service;

import com.example.demo.task.dto.TaskReponseDto;
import com.example.demo.task.dto.TaskRequestDto;
import com.example.demo.task.entity.TaskEntity;
import com.example.demo.task.repository.TaskRepository;
import com.example.demo.user.entity.UserEntity;
import com.example.demo.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Slf4j
@Service
public class TaskService {
    final TaskRepository taskRepository;
    final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository,  UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TaskReponseDto createTask(TaskRequestDto request) {
        UserEntity user = userRepository.findById(request.userId())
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

//    public List<TaskDto> getTask() {
//        return taskRepository.findAll()
//                .stream()
//                .map(task->new TaskDto(
//                        task.getId(),
//                        task.getStatus(),
//                        task.getTitle(),
//                        task.getMessage()
//                ))
//                .toList();
//    }
//
//    public TaskDto updateTask(int id, TaskEntity taskEntity) {
//        TaskEntity existingTask = taskRepository.findById(id)
//                .orElseThrow(() -> new ResponseStatusException(
//                        HttpStatus.NOT_FOUND,
//                        "Task not found: " + id
//                ));
//
//        existingTask.setStatus(taskEntity.getStatus());
//        existingTask.setTitle(taskEntity.getTitle());
//        existingTask.setMessage(taskEntity.getMessage());
//
//        TaskEntity updatedTask = taskRepository.save(existingTask);
//        return new TaskDto(
//                updatedTask.getId(),
//                updatedTask.getStatus(),
//                updatedTask.getTitle(),
//                updatedTask.getMessage()
//        );
//    }
//
//    public TaskDto deleteTask(int id) {
//        TaskEntity existingTask = taskRepository.findById(id)
//                .orElseThrow(() -> new ResponseStatusException(
//                        HttpStatus.NOT_FOUND,
//                        "Task not found: " + id
//                ));
//
//        taskRepository.delete(existingTask);
//        return new TaskDto(
//                existingTask.getId(),
//                existingTask.getStatus(),
//                existingTask.getTitle(),
//                existingTask.getMessage()
//        );
//    }
}
