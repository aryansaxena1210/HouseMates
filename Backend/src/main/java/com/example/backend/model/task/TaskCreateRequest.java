package com.example.backend.model.task;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class TaskCreateRequest {
    @JsonProperty("task_name")
    private String taskName;
    @JsonProperty("due_date")
    private LocalDate dueDate;
    private String type;
    @JsonProperty("user_id")
    private long userId;
    private long houseId;
}


