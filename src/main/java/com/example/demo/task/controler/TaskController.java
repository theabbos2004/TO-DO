package com.example.demo.task.controler;

import com.example.demo.task.dto.TaskReponseDto;
import com.example.demo.task.dto.TaskRequestDto;
import com.example.demo.task.service.TaskService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/task")
public class TaskController {
    final TaskService taskService;
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<TaskReponseDto> getTasks(Authentication authentication, @RequestParam(required = false) String title) {
        return taskService.getTasks(authentication,title);
    }

    @GetMapping("/{id}")
    public TaskReponseDto getTask(@PathVariable int id, Authentication authentication) {
        return taskService.getTask(id, authentication);
    }

    @PostMapping()
    public TaskReponseDto createTask(@RequestBody TaskRequestDto task, Authentication authentication) {
        return taskService.createTask(task, authentication);
    }

    @PutMapping("/{id}")
    public TaskReponseDto updateTask(
            @PathVariable int id,
            @RequestBody TaskRequestDto task,
            Authentication authentication
    ) {
        return taskService.updateTask(id, task, authentication);
    }

    @DeleteMapping("/{id}")
    public TaskReponseDto deleteTask(@PathVariable int id, Authentication authentication) {
        return taskService.deleteTask(id, authentication);
    }
}
