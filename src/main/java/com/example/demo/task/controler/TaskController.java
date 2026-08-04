package com.example.demo.task.controler;

import com.example.demo.task.dto.TaskReponseDto;
import com.example.demo.task.dto.TaskRequestDto;
import com.example.demo.task.service.TaskService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/task")
public class TaskController {
    final TaskService taskService;
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }
    @PostMapping()
    public TaskReponseDto createTask(@RequestBody TaskRequestDto task) {
        return taskService.createTask(task);
    }

    @PutMapping("/{id}")
    public TaskReponseDto updateTask(@PathVariable int id, @RequestBody TaskRequestDto task) {
        return taskService.updateTask(id,task);
    }

    @DeleteMapping("/{id}")
    public TaskReponseDto deleteTask(@PathVariable int id) {
        return taskService.deleteTask(id);
    }
}
