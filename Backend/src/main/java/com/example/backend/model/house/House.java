package com.example.backend.model.house;
import com.example.backend.model.event.Event;
import com.example.backend.model.task.Task;
import com.example.backend.model.user.User;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.nio.channels.Channel;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
public class House {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String address;
    private Boolean greek;

    @OneToMany(mappedBy = "house",cascade = CascadeType.ALL)

    @JsonManagedReference("user-house")
    @ToString.Exclude
    private List<User> users = new ArrayList<>();

    @OneToMany(mappedBy = "house",cascade = CascadeType.ALL)
//    @JsonManagedReference("house-events")
    @JsonIgnore
    private List<Event> events = new ArrayList<>();

    @OneToMany(mappedBy = "house",cascade = CascadeType.ALL)
//    @JsonManagedReference("house-task")
    @JsonIgnore
    private List<Task> tasks = new ArrayList<>();
}
