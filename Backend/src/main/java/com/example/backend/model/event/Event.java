//event

package com.example.backend.model.event;

import com.example.backend.model.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import jakarta.persistence.*;
import java.time.LocalDateTime;

import java.time.LocalDateTime;
import java.util.ArrayList;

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

    @OneToOne
    private User user;
}
