package com.example.backend.model.payment;

import com.example.backend.model.user.User;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Entity
@Getter
@Setter
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    String title;
    Float cost;
    boolean isPaid;
    Date dueDate;

    @ManyToOne
    @JsonManagedReference("user-payment")
    User user;
}
