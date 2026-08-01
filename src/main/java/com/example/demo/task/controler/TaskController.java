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

//    @GetMapping()
//    public List<TaskDto> getTask() {
//        return taskService.getTask();
//    }
//
//    @PutMapping("/{id}")
//    public TaskDto updateTask(@PathVariable int id, @RequestBody TaskEntity task) {
//        return taskService.updateTask(id,task);
//    }
//
//    @DeleteMapping("/{id}")
//    public TaskDto deleteTask(@PathVariable int id) {
//        return taskService.deleteTask(id);
//    }
}
