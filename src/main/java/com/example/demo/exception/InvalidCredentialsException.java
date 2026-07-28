package com.example.demo.exception;

public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Email yoki parol noto'g'ri");
    }
}
