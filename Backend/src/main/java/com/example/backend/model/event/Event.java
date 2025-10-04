//event

package com.example.backend.model.event;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import jakarta.persistence.*;
import java.time.LocalDateTime;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "events")
public class   Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String Description;
    private String Name;
    private LocalDateTime DateTime;
    private int Duration;
    private String Location;
}
