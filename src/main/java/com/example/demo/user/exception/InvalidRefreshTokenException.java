package com.example.demo.user.exception;

import org.springframework.http.HttpStatus;

public class InvalidRefreshTokenException extends ApiException {
    public InvalidRefreshTokenException(String message) {
        super(HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN", message);
    }

    public InvalidRefreshTokenException(String message, Throwable cause) {
        super(HttpStatus.UNAUTHORIZED, "INVALID_REFRESH_TOKEN", message, cause);
    }
}
