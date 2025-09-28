package com.example.backend.model.task;

import java.time.LocalDate;

public class TaskUpdateRequest {
    private String taskName;
    private Boolean isComplete;
    private LocalDate dueDate;
    private String type;

}
