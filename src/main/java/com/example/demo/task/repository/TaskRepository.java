package com.example.demo.task.repository;

import com.example.demo.task.entity.TaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<TaskEntity,Integer> {
    List<TaskEntity> findAllByUser_Id(Integer userId);

    List<TaskEntity> findAllByUser_Username(String username);
}
