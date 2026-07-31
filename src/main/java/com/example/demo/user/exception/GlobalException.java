package com.example.demo.user.exception;

import com.example.demo.user.entity.ErrorEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalException {
    @ExceptionHandler(UsernameAlreadyExistsException.class)
    public ResponseEntity<ErrorEntity> GlobalException(UsernameAlreadyExistsException exception) {
        return new ResponseEntity<>(new ErrorEntity(exception.getMessage()), HttpStatus.CONFLICT);
    }
}
