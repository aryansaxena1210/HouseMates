//event

package com.example.backend.model.event;

import com.example.backend.model.house.House;
import com.example.backend.model.user.User;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "events")
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String description;
    private String name;
    private LocalDateTime dateTime;
    private int duration;
    private String location;


    // Many events -> one user (FK: events.userId)
    @ManyToOne(optional = false) // set true if events can exist without a user
    @JoinColumn(name = "userId", foreignKey = @ForeignKey(name = "fk_events_user"))
    @JsonManagedReference("user-events")   // <- JSON owner: when serializing Event, include its user
    @ToString.Exclude
    private User user;

    @ManyToOne(optional = false)
    @JsonBackReference("house-event")
    @ToString.Exclude
    private House house;
}
