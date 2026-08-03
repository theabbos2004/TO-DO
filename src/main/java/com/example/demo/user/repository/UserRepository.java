package com.example.demo.user.repository;
import com.example.demo.user.entity.UserEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface UserRepository extends JpaRepository<UserEntity, Integer>{
    boolean existsByUsername(String username);

    @EntityGraph(attributePaths = "tasks")
    @Query("select distinct u from UserEntity u")
    List<UserEntity> findAllWithTasks();
}
