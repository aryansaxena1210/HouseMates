package com.example.backend.model.task;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskStatusUpdateRequest {
    private Boolean isComplete;
}
