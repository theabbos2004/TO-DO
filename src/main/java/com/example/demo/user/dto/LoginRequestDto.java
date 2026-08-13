package com.example.demo.user.dto;

import jakarta.validation.constraints.NotBlank;

public class LoginRequestDto{
        @NotBlank(message = "is required")
        private String username;
        @NotBlank(message = "is required")
        private String password;
        public String username() {
            return username;
        }
        public void setUsername(String username) {
            this.username = username;
        }
        public String password() {
            return password;
        }
        public void setPassword(String password) {
            this.password = password;
        }
}
