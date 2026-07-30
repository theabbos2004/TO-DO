package com.example.demo.user.exception;

public interface UserException extends RuntimeException{
    final private String meassage;
    public UserException(String message){
        this.meassage = message;
    }
    public String usernameAlreadyExistsException(){
        return this.meassage;
    }
}
