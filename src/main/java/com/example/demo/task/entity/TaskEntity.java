package com.example.demo.task.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name="tasks")

public class TaskEntity {
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private int id;
    private String status;

    private String title;

    private String message;
    public Integer getId() {return id;}
    public void setId(Integer id) {this.id = id;}
    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {this.status = status;}
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {this.title = title;}
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {this.message = message;}
}
