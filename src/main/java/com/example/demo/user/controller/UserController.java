package com.example.demo.user.controller;

import com.example.demo.user.dto.AdminUserRequestDto;
import com.example.demo.user.dto.LoginRequestDto;
import com.example.demo.user.dto.LoginResponseDto;
import com.example.demo.user.dto.RefreshTokenRequestDto;
import com.example.demo.user.dto.UserDto;
import com.example.demo.user.dto.UserProfileRequestDto;
import com.example.demo.user.dto.UserResponseDto;
import com.example.demo.user.entity.UserEntity;
import com.example.demo.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("login")
    public LoginResponseDto loginUser(@Valid @RequestBody LoginRequestDto request) {
        return userService.login(request);
    }

    @PostMapping("refresh")
    public LoginResponseDto refreshToken(@Valid @RequestBody RefreshTokenRequestDto request) {
        return userService.refreshToken(request);
    }

    @PutMapping("profile")
    public UserDto updateProfile(
            @Valid @RequestBody UserProfileRequestDto request,
            Authentication authentication
    ) {
        return userService.updateProfile(authentication, request);
    }

    @GetMapping("users")
    public Page<UserDto> getAllUsers(
            @RequestParam(required = false) String username,
            @PageableDefault(sort = "username", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        if (username == null || username.isBlank()) {
            return userService.getUsers(pageable);
        }
        return userService.getUsers(username, pageable);
    }

    @GetMapping("users/{id}")
    public UserResponseDto getUserById(@PathVariable int id, Authentication authentication) {
        return userService.getUser(id, authentication);
    }

    @PostMapping("users")
    public UserDto createUser(@Valid @RequestBody AdminUserRequestDto request) {
        return userService.createUser(request);
    }

    @PutMapping("users/{id}")
    public UserDto updateUser(@PathVariable int id, @Valid @RequestBody AdminUserRequestDto request) {
        return userService.updateUser(id, request);
    }

    @DeleteMapping("users/{id}")
    public UserDto deleteUser(@PathVariable int id) {
        return userService.deleteUser(id);
    }
}
