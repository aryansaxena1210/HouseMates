package com.example.backend.model.task;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class TaskUpdateRequest {

    @JsonProperty("task_name")
    private String taskName;
    @JsonProperty("is_complete")
    private Boolean isComplete;
    @JsonProperty("due_date")
    private LocalDate dueDate;
    private String type;

}
