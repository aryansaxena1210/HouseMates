//EventCreateRequest

package com.example.backend.model.event;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class EventCreateRequest {
    private String eventName;
    private String eventDescription;
    private String eventLocation;
    private LocalDateTime eventDateTime;
    private int eventDuration;
}
