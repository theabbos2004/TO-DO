package com.example.demo.task.service;

import com.example.demo.task.authorization.TaskAccessService;
import com.example.demo.task.dto.TaskReponseDto;
import com.example.demo.task.dto.TaskRequestDto;
import com.example.demo.task.entity.TaskEntity;
import com.example.demo.task.enums.TaskStatus;
import com.example.demo.task.mapper.TaskMapper;
import com.example.demo.task.repository.TaskRepository;
import com.example.demo.user.entity.UserEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class TaskService {
    private final TaskRepository taskRepository;
    private final TaskAccessService taskAccessService;

    public TaskService(TaskRepository taskRepository, TaskAccessService taskAccessService) {
        this.taskRepository = taskRepository;
        this.taskAccessService = taskAccessService;
    }

    @Transactional(readOnly = true)
    public List<TaskReponseDto> getTasks(Authentication authentication,String title) {
        String searchTitle = title == null ? "" : title.trim().toLowerCase(Locale.ROOT);

        return taskAccessService.findAccessibleTasks(authentication)
                .stream()
                .filter(task -> searchTitle.isBlank()
                        || (task.getTitle() != null
                        && task.getTitle().toLowerCase(Locale.ROOT).contains(searchTitle)))
                .map(TaskMapper::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public TaskReponseDto getTask(int id, Authentication authentication) {
        return TaskMapper.toResponseDto(taskAccessService.findAccessibleTask(id, authentication));
    }

    public TaskReponseDto createTask(TaskRequestDto request, Authentication authentication) {
        UserEntity owner = taskAccessService.resolveOwner(request.userId(), authentication);

        TaskEntity task = new TaskEntity();
        task.setStatus(request.status() == null ? TaskStatus.CREATED : request.status());
        task.setTitle(request.title());
        task.setMessage(request.message());
        task.setUser(owner);

        return TaskMapper.toResponseDto(taskRepository.save(task));
    }

    public TaskReponseDto updateTask(int id, TaskRequestDto task, Authentication authentication) {
        TaskEntity existingTask = taskAccessService.findAccessibleTask(id, authentication);

        existingTask.setStatus(task.status() == null ? existingTask.getStatus() : task.status());
        existingTask.setTitle(task.title() == null ? existingTask.getTitle() : task.title());
        existingTask.setMessage(task.message() == null ? existingTask.getMessage() : task.message());

        return TaskMapper.toResponseDto(taskRepository.save(existingTask));
    }

    public TaskReponseDto deleteTask(int id, Authentication authentication) {
        TaskEntity existingTask = taskAccessService.findAccessibleTask(id, authentication);
        taskRepository.delete(existingTask);
        return TaskMapper.toResponseDto(existingTask, TaskStatus.DELETED);
    }
}
