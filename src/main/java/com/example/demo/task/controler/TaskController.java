package com.example.demo.task.controler;

import com.example.demo.task.dto.TaskDto;
import com.example.demo.task.entity.TaskEntity;
import com.example.demo.task.service.TaskService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class TaskController {
    final TaskService taskService;
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }
    @PostMapping("/task")
    public TaskDto createTask(@RequestBody TaskEntity task) {
        return taskService.createTask(task);
    }
}
