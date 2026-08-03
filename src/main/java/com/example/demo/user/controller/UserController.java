package com.example.demo.user.controller;

import com.example.demo.user.dto.UserDto;
import com.example.demo.user.dto.UserResponseDto;
import com.example.demo.user.entity.UserEntity;
import com.example.demo.user.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/auth")
public class UserController {
    private final UserService userService;
    public UserController(UserService userService) {
        this.userService = userService;
    }
    @PostMapping("register")
    public UserDto registerUser(@RequestBody UserEntity user) {
        return userService.register(user);
    }

    @GetMapping("/users")
    public List<UserResponseDto> getUsers() {
        return userService.getUsers();
    }

    @GetMapping("/users/{id}")
    public UserResponseDto getUser(@PathVariable int id) {
        return userService.getUser(id);
    }
}
