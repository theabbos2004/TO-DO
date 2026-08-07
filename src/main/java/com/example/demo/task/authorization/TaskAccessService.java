package com.example.demo.task.authorization;

import com.example.demo.task.entity.TaskEntity;
import com.example.demo.task.repository.TaskRepository;
import com.example.demo.user.entity.UserEntity;
import com.example.demo.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class TaskAccessService {
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskAccessService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    public List<TaskEntity> findAccessibleTasks(Authentication authentication) {
        return isAdmin(authentication)
                ? taskRepository.findAll()
                : taskRepository.findAllByUser_Username(authentication.getName());
    }

    public TaskEntity findAccessibleTask(int id, Authentication authentication) {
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

    public UserEntity resolveOwner(Integer requestedUserId, Authentication authentication) {
        UserEntity authenticatedUser = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Authenticated user no longer exists"
                ));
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

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }

    private ResponseStatusException forbidden() {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot access another user's task");
    }
}
