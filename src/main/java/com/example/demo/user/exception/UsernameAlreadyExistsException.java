package com.example.demo.user.exception;

import org.springframework.http.HttpStatus;

public class UsernameAlreadyExistsException extends ApiException {
    public UsernameAlreadyExistsException (String message) {
        super(HttpStatus.CONFLICT, "USERNAME_ALREADY_EXISTS", message);
    }
}
