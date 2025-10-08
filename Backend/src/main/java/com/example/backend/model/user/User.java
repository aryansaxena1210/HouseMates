package com.example.backend.model.user;

import com.example.backend.model.task.Task;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    private String passwordHash;

    @ManyToMany(mappedBy = "assignedUsers")
    @JsonBackReference
    private List<Task> tasks = new ArrayList<>();
}