package com.example.demo.user.service;

import com.example.demo.user.dto.UserDto;
import com.example.demo.user.entity.UserEntity;
import com.example.demo.user.exception.UserException;
import com.example.demo.user.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    final private UserRepository userRepository;
    final private UserException userException;
    public UserService(UserRepository userRepository, UserException userException) {
        this.userRepository = userRepository;
        this.userException= userException;
    }
    public UserDto register(UserEntity user) {
        if(userRepository.existsByUsername(user.getUsername())){
            throw new userException.usernameAlreadyExistsException(
                    "Username '" + user.getUsername() + "' already exists"
            )
        }
        UserEntity savedUser = userRepository.save(user);
        return new UserDto(savedUser.getUsername());
    }
}
