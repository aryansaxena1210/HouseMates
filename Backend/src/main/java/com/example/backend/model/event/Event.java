//event

package com.example.backend.model.event;

import com.example.backend.model.user.User;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import jakarta.persistence.*;
import lombok.ToString;

import java.time.LocalDateTime;

import java.time.LocalDateTime;
import java.util.ArrayList;

@Getter
@Setter
@Entity
@Table(name = "events")
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String Description;
    private String Name;
    private LocalDateTime DateTime;
    private int Duration;
    private String Location;


    // Many events -> one user (FK: events.userId)
    @ManyToOne(fetch = FetchType.LAZY, optional = false) // set true if events can exist without a user
    @JoinColumn(name = "userId", foreignKey = @ForeignKey(name = "fk_events_user"))
    @JsonManagedReference("user-events")   // <- JSON owner: when serializing Event, include its user
    @ToString.Exclude
    private User user;
}
