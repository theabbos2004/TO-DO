package com.example.demo.task.authorization;

import com.example.demo.task.entity.TaskEntity;
import com.example.demo.task.repository.TaskRepository;
import com.example.demo.user.entity.UserEntity;
import com.example.demo.user.exception.ForbiddenOperationException;
import com.example.demo.user.exception.ResourceNotFoundException;
import com.example.demo.user.exception.UnauthorizedException;
import com.example.demo.user.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
                .orElseThrow(() -> new ResourceNotFoundException(
                        "TASK_NOT_FOUND",
                        "Task with id " + id + " not found"
                ));
        if (!isAdmin(authentication) && !task.getUser().getUsername().equals(authentication.getName())) {
            throw forbidden();
        }
        return task;
    }

    public UserEntity resolveOwner(Integer requestedUserId, Authentication authentication) {
        UserEntity authenticatedUser = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new UnauthorizedException(
                        "AUTHENTICATED_USER_NOT_FOUND",
                        "Authenticated user no longer exists"
                ));
        if (requestedUserId == null || requestedUserId.equals(authenticatedUser.getId())) {
            return authenticatedUser;
        }
        if (!isAdmin(authentication)) {
            throw forbidden();
        }
        return userRepository.findById(requestedUserId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "USER_NOT_FOUND",
                        "User with id " + requestedUserId + " not found"
                ));
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }

    private ForbiddenOperationException forbidden() {
        return new ForbiddenOperationException("You cannot access another user's task");
    }
}
