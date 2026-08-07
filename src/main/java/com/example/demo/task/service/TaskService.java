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
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Slf4j
@Service
@Transactional
public class TaskService {
    final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<TaskReponseDto> getTasks(Authentication authentication) {
        List<TaskEntity> tasks = isAdmin(authentication)
                ? taskRepository.findAll()
                : taskRepository.findAllByUser_Username(authentication.getName());
        return tasks.stream().map(this::toResponseDto).toList();
    }

    @Transactional(readOnly = true)
    public TaskReponseDto getTask(int id, Authentication authentication) {
        return toResponseDto(findAccessibleTask(id, authentication));
    }

    public TaskReponseDto createTask(TaskRequestDto request, Authentication authentication) {
        UserEntity authenticatedUser = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user no longer exists"
                ));
        UserEntity owner = resolveOwner(request.userId(), authenticatedUser, authentication);

        TaskEntity task = new TaskEntity();
        task.setStatus(request.status() == null ? TaskStatus.CREATED : request.status());
        task.setTitle(request.title());
        task.setMessage(request.message());
        task.setUser(owner);

        return toResponseDto(taskRepository.save(task));
    }

    public TaskReponseDto updateTask(int id, TaskRequestDto task, Authentication authentication) {
        TaskEntity existingTask = findAccessibleTask(id, authentication);

        existingTask.setStatus(task.status() == null ? existingTask.getStatus() : task.status());
        existingTask.setTitle(task.title() == null ? existingTask.getTitle() : task.title());
        existingTask.setMessage(task.message()==null ? existingTask.getMessage() : task.message());

        return toResponseDto(taskRepository.save(existingTask));
    }

    public TaskReponseDto deleteTask(int id, Authentication authentication) {
        TaskEntity existingTask = findAccessibleTask(id, authentication);
        taskRepository.delete(existingTask);
        return new TaskReponseDto(
                existingTask.getId(),
                TaskStatus.DELETED,
                existingTask.getTitle(),
                existingTask.getMessage()
        );
    }

    private UserEntity resolveOwner(
            Integer requestedUserId,
            UserEntity authenticatedUser,
            Authentication authentication
    ) {
        if (requestedUserId == null || requestedUserId.equals(authenticatedUser.getId())) {
            return authenticatedUser;
        }
        if (!isAdmin(authentication)) {
            throw forbidden();
        }
        return userRepository.findById(requestedUserId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found: " + requestedUserId
                ));
    }

    private TaskEntity findAccessibleTask(int id, Authentication authentication) {
        TaskEntity task = taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Task not found: " + id
                ));
        if (!isAdmin(authentication) && !task.getUser().getUsername().equals(authentication.getName())) {
            throw forbidden();
        }
        return task;
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }

    private ResponseStatusException forbidden() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot access another user's task");
    }

    private TaskReponseDto toResponseDto(TaskEntity task) {
        return new TaskReponseDto(
                task.getId(),
                task.getStatus(),
                task.getTitle(),
                task.getMessage()
        );
    }
}
