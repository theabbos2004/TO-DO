package com.example.demo.user.service;

import com.example.demo.task.dto.TaskReponseDto;
import com.example.demo.user.dto.UserDto;
import com.example.demo.user.dto.UserResponseDto;
import com.example.demo.user.entity.UserEntity;
import com.example.demo.user.exception.UsernameAlreadyExistsException;
import com.example.demo.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserService {
    final private UserRepository userRepository;
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    public UserDto register(UserEntity user) {
        if(userRepository.existsByUsername(user.getUsername())){
            throw new UsernameAlreadyExistsException("`username` already exists");
        }
        else{
            UserEntity savedUser = userRepository.save(user);
            return new UserDto(savedUser.getUsername());
        }
    }

    @Transactional(readOnly = true)
    public List<UserResponseDto> getUsers() {
        return userRepository.findAllWithTasks()
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponseDto getUser(int id) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found: " + id
                ));

        return toResponseDto(user);
    }

    private UserResponseDto toResponseDto(UserEntity user) {
        List<TaskReponseDto> tasks = user.getTasks()
                .stream()
                .map(task -> new TaskReponseDto(
                        task.getId(),
                        task.getStatus(),
                        task.getTitle(),
                        task.getMessage()
                ))
                .toList();

        return new UserResponseDto(
                user.getId(),
                user.getUsername(),
                tasks
        );
    }
}
