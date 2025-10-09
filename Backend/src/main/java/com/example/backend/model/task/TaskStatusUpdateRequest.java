package com.example.backend.model.task;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TaskStatusUpdateRequest {
    @JsonProperty("is_complete")
    private Boolean isComplete;
}
