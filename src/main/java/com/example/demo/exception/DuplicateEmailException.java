package com.example.demo.exception;

public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException() {
        super("Bu email bilan foydalanuvchi mavjud");
    }
}
