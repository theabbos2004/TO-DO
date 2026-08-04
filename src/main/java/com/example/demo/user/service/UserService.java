package com.example.demo.user.service;

import com.example.demo.task.dto.TaskReponseDto;
import com.example.demo.task.entity.TaskEntity;
import com.example.demo.user.dto.UserDto;
import com.example.demo.user.dto.UserResponseDto;
import com.example.demo.user.entity.UserEntity;
import com.example.demo.user.exception.UsernameAlreadyExistsException;
import com.example.demo.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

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
            return new UserDto(savedUser.getId(),savedUser.getUsername());
        }
    }
    public List<UserDto> getUsers() {
        List<UserDto> users = userRepository.findAll()
                .stream()
                .map(user->new UserDto(
                        user.getId(),
                        user.getUsername()
                ))
                .toList();
        return users;
    }

    public UserResponseDto getUser(Integer id) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found: " + id
                ));
        List<TaskReponseDto> tasks = user.getTasks()
                .stream()
                .map(task-> new TaskReponseDto(
                        task.getId(),
                        task.getStatus(),
                        task.getMessage(),
                        task.getTitle()
                )).toList();
        return new UserResponseDto(user.getId(), user.getUsername(), tasks);
    }
}
