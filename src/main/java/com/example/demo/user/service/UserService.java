package com.example.demo.user.service;

import com.example.demo.task.dto.TaskReponseDto;
import com.example.demo.task.repository.TaskRepository;
import com.example.demo.security.JwtService;
import com.example.demo.user.dto.AdminUserRequestDto;
import com.example.demo.user.dto.LoginRequestDto;
import com.example.demo.user.dto.LoginResponseDto;
import com.example.demo.user.dto.UserDto;
import com.example.demo.user.dto.UserResponseDto;
import com.example.demo.user.entity.UserEntity;
import com.example.demo.user.enums.UserRole;
import com.example.demo.user.exception.UsernameAlreadyExistsException;
import com.example.demo.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Slf4j
@Service
public class UserService {
    final private UserRepository userRepository;
    final private TaskRepository taskRepository;
    final private PasswordEncoder passwordEncoder;
    final private JwtService jwtService;

    public UserService(
            UserRepository userRepository,
            TaskRepository taskRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }
    public UserDto register(UserEntity user) {
        if(userRepository.existsByUsername(user.getUsername())){
            throw new UsernameAlreadyExistsException("`username` already exists");
        }
        else{
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            user.setRole(UserRole.USER);
            UserEntity savedUser = userRepository.save(user);
            return toUserDto(savedUser);
        }
    }

    public LoginResponseDto login(LoginRequestDto request) {
        UserEntity existingUser = userRepository
                .findByUsername(request.username())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Username or password is incorrect"
                        )
                );
        if (!passwordEncoder.matches(request.password(), existingUser.getPassword())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Username or password is incorrect"
            );
        }

        return new LoginResponseDto(
                existingUser.getId(),
                existingUser.getUsername(),
                existingUser.getRole().name(),
                jwtService.generateToken(existingUser),
                "Bearer",
                jwtService.getExpirationSeconds()
        );
    }

    public List<UserDto> getUsers() {
        List<UserDto> users = userRepository.findAll()
                .stream()
                .map(user->new UserDto(
                        user.getId(),
                        user.getUsername(),
                        user.getRole()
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
        List<TaskReponseDto> tasks = taskRepository.findAllByUser_Id(user.getId())
                .stream()
                .map(task-> new TaskReponseDto(
                        task.getId(),
                        task.getStatus(),
                        task.getTitle(),
                        task.getMessage()
                )).toList();
        return new UserResponseDto(user.getId(), user.getUsername(), user.getRole(), tasks);
    }

    public UserDto createUser(AdminUserRequestDto request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new UsernameAlreadyExistsException("`username` already exists");
        }

        UserEntity user = new UserEntity();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        return toUserDto(userRepository.save(user));
    }

    public UserDto updateUser(Integer id, AdminUserRequestDto request) {
        UserEntity user = findUser(id);
        if (userRepository.existsByUsernameAndIdNot(request.username(), id)) {
            throw new UsernameAlreadyExistsException("`username` already exists");
        }

        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(request.role());
        return toUserDto(userRepository.save(user));
    }

    public UserDto deleteUser(Integer id) {
        UserEntity user = findUser(id);
        userRepository.delete(user);
        return toUserDto(user);
    }

    private UserEntity findUser(Integer id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found: " + id
                ));
    }

    private UserDto toUserDto(UserEntity user) {
        return new UserDto(user.getId(), user.getUsername(), user.getRole());
    }
}
