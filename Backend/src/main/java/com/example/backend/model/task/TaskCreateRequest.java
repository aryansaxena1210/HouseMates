package com.example.backend.model.task;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class TaskCreateRequest {
    private String taskName;
    private LocalDate dueDate;
    private String type;
    private long userId;
}


